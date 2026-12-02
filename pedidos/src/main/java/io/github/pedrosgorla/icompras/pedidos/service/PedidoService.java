package io.github.pedrosgorla.icompras.pedidos.service;

import io.github.pedrosgorla.icompras.pedidos.client.ServiceBancarioClient;
import io.github.pedrosgorla.icompras.pedidos.model.ItemPedido;
import io.github.pedrosgorla.icompras.pedidos.model.Pedido;
import io.github.pedrosgorla.icompras.pedidos.repository.ItemPedidoRepository;
import io.github.pedrosgorla.icompras.pedidos.repository.PedidoRepository;
import io.github.pedrosgorla.icompras.pedidos.validator.PedidoValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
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
}
