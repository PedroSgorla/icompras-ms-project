package io.github.pedrosgorla.icompras.pedidos.controller.dto;

import io.github.pedrosgorla.icompras.pedidos.enums.TipoPagamento;

public record NovoPagamentoDTO(Long codigoPedido, String dados, TipoPagamento tipoPagamento) {
}
