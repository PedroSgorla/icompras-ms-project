package io.github.pedrosgorla.icompras.faturamento.subscriber.representation;

import java.math.BigDecimal;

public record ItemPedidoRepresentation(Long codigoProduto, String nomeProduto, Integer quantidade, BigDecimal valorUnitario) {

    public BigDecimal getTotal(){
        return valorUnitario.multiply(BigDecimal.valueOf(quantidade));
    }
}
