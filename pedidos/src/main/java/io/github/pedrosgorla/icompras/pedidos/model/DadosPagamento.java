package io.github.pedrosgorla.icompras.pedidos.model;

import io.github.pedrosgorla.icompras.pedidos.enums.TipoPagamento;
import lombok.Data;

@Data
public class DadosPagamento {
    private String dados;
    private TipoPagamento tipoPagamento;
}
