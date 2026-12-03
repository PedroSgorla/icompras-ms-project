package io.github.pedrosgorla.icompras.pedidos.controller;

import io.github.pedrosgorla.icompras.pedidos.controller.dto.RecebimentoCallbackPagamentoDTO;
import io.github.pedrosgorla.icompras.pedidos.service.PedidoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pedidos/callback-pagamentos")
@RequiredArgsConstructor
public class RecebimentoCallbackPagementoController {

    private final PedidoService pedidoService;

    @PostMapping
    public ResponseEntity<Object> atulizarStatusPagamento(
            @RequestBody RecebimentoCallbackPagamentoDTO body,
            @RequestHeader(required = true, name = "apiKey") String apiKey
            ){

        pedidoService.atualizarStatusPagamento(body.codigo(), body.chavePagamento(), body.status(), body.observacoes());

        return ResponseEntity.ok().build();
    }
}
