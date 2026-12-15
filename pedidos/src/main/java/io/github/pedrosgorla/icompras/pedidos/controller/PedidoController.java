package io.github.pedrosgorla.icompras.pedidos.controller;

import io.github.pedrosgorla.icompras.pedidos.controller.dto.NovoPagamentoDTO;
import io.github.pedrosgorla.icompras.pedidos.controller.dto.NovoPedidoDTO;
import io.github.pedrosgorla.icompras.pedidos.controller.mappers.PedidoMapper;
import io.github.pedrosgorla.icompras.pedidos.exception.ItemNaoEncontradoException;
import io.github.pedrosgorla.icompras.pedidos.exception.ValidationException;
import io.github.pedrosgorla.icompras.pedidos.model.ErroResposta;
import io.github.pedrosgorla.icompras.pedidos.publisher.PedidoMapperRepresentation;
import io.github.pedrosgorla.icompras.pedidos.publisher.representation.PedidoRepresentation;
import io.github.pedrosgorla.icompras.pedidos.service.PedidoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("pedidos")
@RequiredArgsConstructor
public class PedidoController {

    private final PedidoService service;
    private final PedidoMapper pedidoMapper;
    private final PedidoMapperRepresentation pedidoMapperRepresentation;

    @PostMapping
    public ResponseEntity<Object> criar(@RequestBody NovoPedidoDTO novoPedidoDTO){
        try{
            var pedido = pedidoMapper.map(novoPedidoDTO);
            var novoPedido = service.criarPedido(pedido);
            return ResponseEntity.ok(novoPedido.getCodigo());
        } catch(ValidationException e){
            var erro = new ErroResposta("Erro de validação", e.getField(), e.getMessage());
            return ResponseEntity.badRequest().body(erro);
        }
    }

    @PostMapping("pagamentos")
    public ResponseEntity<Object> adicionarNovoPagamento(@RequestBody NovoPagamentoDTO novoPagamentoDTO){
        try{
            service.adicionarNovoPagamento(novoPagamentoDTO.codigoPedido(), novoPagamentoDTO.dados(), novoPagamentoDTO.tipoPagamento());
            return ResponseEntity.noContent().build();
        } catch (ItemNaoEncontradoException e) {
            var error = new ErroResposta("Item não encontrado", "codigoPedido", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("{codigo}")
    public ResponseEntity<PedidoRepresentation> obterDetalhesPedido(@PathVariable("codigo") Long codigo){
        return service
                .carregarDadosCompletosPedido(codigo)
                .map(pedidoMapperRepresentation::map)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());

    }
}
