package io.github.pedrosgorla.icompras.pedidos.service;

import io.github.pedrosgorla.icompras.pedidos.client.ServiceBancarioClient;
import io.github.pedrosgorla.icompras.pedidos.enums.StatusPedido;
import io.github.pedrosgorla.icompras.pedidos.model.ItemPedido;
import io.github.pedrosgorla.icompras.pedidos.model.Pedido;
import io.github.pedrosgorla.icompras.pedidos.repository.ItemPedidoRepository;
import io.github.pedrosgorla.icompras.pedidos.repository.PedidoRepository;
import io.github.pedrosgorla.icompras.pedidos.validator.PedidoValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PedidoService {

    private final PedidoRepository repository;
    private final ItemPedidoRepository itemPedidoRepository;
    private final PedidoValidator pedidoValidator;
    private final ServiceBancarioClient serviceBancarioClient;

    @Transactional
    public Pedido criarPedido(Pedido pedidoCriado){

        pedidoValidator.validator(pedidoCriado);
        realizarPersistencia(pedidoCriado);
        obterSolicitacaoPagamento(pedidoCriado);

        return pedidoCriado;
    }

    private void obterSolicitacaoPagamento(Pedido pedidoCriado) {
        var chavePagamento = serviceBancarioClient.solicitarPagamento(pedidoCriado);
        pedidoCriado.setChavePagamento(chavePagamento);
    }

    private void realizarPersistencia(Pedido pedidoCriado) {
        repository.save(pedidoCriado);
        itemPedidoRepository.saveAll(pedidoCriado.getItens());
    }

    public void atualizarStatusPagamento(Long codigoPedido, String chavePagemento, boolean sucesso, String observacoes) {

        var pedidoEncontrado = repository.findByCodigoAndChavePagamento(codigoPedido, chavePagemento);

        if(pedidoEncontrado.isEmpty()){
            var messsage = String.format("Pedido não encontrado para o código %d e chave de pagamento %s", codigoPedido, chavePagemento);
            log.error(messsage);
            return;
        }

        Pedido pedido = pedidoEncontrado.get();

        if(sucesso){
            pedido.setStatus(StatusPedido.PAGO);
        } else {
            pedido.setStatus(StatusPedido.ERRO_PAGAMENTO);
            pedido.setObservacoes(observacoes);
        }

        repository.save(pedido);
    }
}
