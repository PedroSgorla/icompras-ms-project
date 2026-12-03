package io.github.pedrosgorla.icompras.pedidos.validator;

import feign.FeignException;
import io.github.pedrosgorla.icompras.pedidos.client.ClientesClient;
import io.github.pedrosgorla.icompras.pedidos.client.ProdutosClient;
import io.github.pedrosgorla.icompras.pedidos.client.representation.ClienteRepresentation;
import io.github.pedrosgorla.icompras.pedidos.client.representation.ProdutoRepresentation;
import io.github.pedrosgorla.icompras.pedidos.exception.ValidationException;
import io.github.pedrosgorla.icompras.pedidos.model.ItemPedido;
import io.github.pedrosgorla.icompras.pedidos.model.Pedido;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class PedidoValidator {

    private final ProdutosClient produtosClient;
    private final ClientesClient clientesClient;

    public void validator(Pedido pedido) {
        Long codigoCliente = pedido.getCodigoCliente();
        validarCliente(codigoCliente);
        pedido.getItens().forEach(this::validarItem);
    }

    private void validarCliente(Long codigoCliente){
        try {
            ResponseEntity<ClienteRepresentation> clienteRepresentationResponseEntity = clientesClient.obterDados(codigoCliente);
            ClienteRepresentation cliente = clienteRepresentationResponseEntity.getBody();
            log.info("Cliente de codigo {} encontrado: {}", cliente.codigo(), cliente.nome());
        }catch (FeignException.NotFound e){
            var message = String.format("Cliente de codigo %d não encontrado", codigoCliente);
            throw new ValidationException("codigoCliente", message);
        }
    }

    private void validarItem(ItemPedido itemPedido){
        try {
            ResponseEntity<ProdutoRepresentation> produtoRepresentationResponseEntity = produtosClient.obterDados(itemPedido.getCodigoProduto());
            ProdutoRepresentation produto = produtoRepresentationResponseEntity.getBody();
            log.info("Produto de codigo {} encontrado: {}", produto.codigo(), produto.nome());
        } catch (FeignException.NotFound e){
            var message = String.format("Produto de codigo %d não encontrado", itemPedido.getCodigoProduto());
            throw new ValidationException("codigoProduto", message);
        }
    }
}
