package io.github.pedrosgorla.icompras.pedidos.validator;

import io.github.pedrosgorla.icompras.pedidos.client.ClientesClient;
import io.github.pedrosgorla.icompras.pedidos.client.ProdutosClient;
import io.github.pedrosgorla.icompras.pedidos.client.representation.ProdutoRepresentation;
import io.github.pedrosgorla.icompras.pedidos.model.ItemPedido;
import io.github.pedrosgorla.icompras.pedidos.model.Pedido;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class PedidoValidator {

    private final ProdutosClient produtosClient;
    private final ClientesClient clientesClient;

    public void validator(Pedido pedido) {
        Long codigoCliente = pedido.getCodigoCliente();
        validarCliente(codigoCliente);
        pedido.getItens().forEach(this::validarItem);
    }

    private void validarCliente(Long codigoCliente){

    }

    private void validarItem(ItemPedido itemPedido){

    }
}
