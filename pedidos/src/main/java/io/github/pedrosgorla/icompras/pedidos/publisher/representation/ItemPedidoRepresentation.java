package io.github.pedrosgorla.icompras.pedidos.publisher.representation;

import java.math.BigDecimal;

public record ItemPedidoRepresentation(Long codigoProduto, String nomeProduto, Integer quantidade, BigDecimal valorUnitario) {

    public BigDecimal getTotal(){
        return valorUnitario.multiply(BigDecimal.valueOf(quantidade));
    }
}
