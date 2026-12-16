package io.github.pedrosgorla.icompras.pedidos.service;

import io.github.pedrosgorla.icompras.pedidos.client.ClientesClient;
import io.github.pedrosgorla.icompras.pedidos.client.ProdutosClient;
import io.github.pedrosgorla.icompras.pedidos.client.ServiceBancarioClient;
import io.github.pedrosgorla.icompras.pedidos.client.representation.ClienteRepresentation;
import io.github.pedrosgorla.icompras.pedidos.client.representation.ProdutoRepresentation;
import io.github.pedrosgorla.icompras.pedidos.enums.StatusPedido;
import io.github.pedrosgorla.icompras.pedidos.enums.TipoPagamento;
import io.github.pedrosgorla.icompras.pedidos.exception.ItemNaoEncontradoException;
import io.github.pedrosgorla.icompras.pedidos.model.DadosPagamento;
import io.github.pedrosgorla.icompras.pedidos.model.ItemPedido;
import io.github.pedrosgorla.icompras.pedidos.model.Pedido;
import io.github.pedrosgorla.icompras.pedidos.publisher.PagamentoPublisher;
import io.github.pedrosgorla.icompras.pedidos.repository.ItemPedidoRepository;
import io.github.pedrosgorla.icompras.pedidos.repository.PedidoRepository;
import io.github.pedrosgorla.icompras.pedidos.validator.PedidoValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PedidoService {

    private final PedidoRepository repository;
    private final ItemPedidoRepository itemPedidoRepository;
    private final PedidoValidator pedidoValidator;
    private final ServiceBancarioClient serviceBancarioClient;
    private final ClientesClient apiClientes;
    private final ProdutosClient apiProdutos;
    private final PagamentoPublisher pagamentoPublisher;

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
            completarEPublicarPedidoPago(pedido);
        } else {
            pedido.setStatus(StatusPedido.ERRO_PAGAMENTO);
            pedido.setObservacoes(observacoes);
        }

        repository.save(pedido);
    }

    private void completarEPublicarPedidoPago(Pedido pedido) {
        pedido.setStatus(StatusPedido.PAGO);
        carregarDadosCliente(pedido);
        carregarItensPedido(pedido);
        pagamentoPublisher.publisher(pedido);
    }

    @Transactional
    public void adicionarNovoPagamento(Long codigo, String dadosCartao, TipoPagamento tipoPagamento){
        var pedidoEncontrado = repository.findById(codigo);

        if(pedidoEncontrado.isEmpty()){
            throw new ItemNaoEncontradoException("Pedido não encontrado para o código");
        }

        var pedido = pedidoEncontrado.get();

        DadosPagamento dadosPagamento = new DadosPagamento();
        dadosPagamento.setTipoPagamento(tipoPagamento);
        dadosPagamento.setDados(dadosCartao);

        pedido.setDadosPagamento(dadosPagamento);
        pedido.setStatus(StatusPedido.REALIZADO);
        pedido.setObservacoes("Aguardando callback do webhook do banco");

        String novaChavePagamento = serviceBancarioClient.solicitarPagamento(pedido);
        pedido.setChavePagamento(novaChavePagamento);

        repository.save(pedido);
    }

    public Optional<Pedido> carregarDadosCompletosPedido(Long codigo){
        Optional<Pedido> pedido = repository.findById(codigo);
        pedido.ifPresent(this::carregarDadosCliente);
        pedido.ifPresent(this::carregarItensPedido);
        return pedido;
    }

    private void carregarDadosCliente(Pedido pedido){
        Long codigoCliente = pedido.getCodigoCliente();
        ResponseEntity<ClienteRepresentation> clienteRepresentationResponseEntity = apiClientes.obterDados(codigoCliente);
        pedido.setClienteRepresentation(clienteRepresentationResponseEntity.getBody());
    }

    private void carregarItensPedido(Pedido pedido){
        List<ItemPedido> itens = itemPedidoRepository.findByPedido(pedido);
        pedido.setItens(itens);
        pedido.getItens().forEach(this::carregarDadosProduto);
    }

    private void carregarDadosProduto(ItemPedido itemPedido){
        Long codigoProduto = itemPedido.getCodigoProduto();
        ResponseEntity<ProdutoRepresentation> produtoRepresentationResponseEntity = apiProdutos.obterDados(codigoProduto);
        itemPedido.setNomeProduto(produtoRepresentationResponseEntity.getBody().nome());
    }
}
