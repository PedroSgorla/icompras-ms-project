package io.github.pedrosgorla.icompras.pedidos.publisher.representation;

import io.github.pedrosgorla.icompras.pedidos.enums.StatusPedido;

import java.math.BigDecimal;
import java.util.List;

public record PedidoRepresentation(Long codigo,
                                   Long codigoCliente,
                                   String nome,
                                   String cpf,
                                   String logradouro,
                                   String numero,
                                   String bairro,
                                   String email,
                                   String telefone,
                                   String dataPedido,
                                   BigDecimal total,
                                   StatusPedido status,
                                   List<ItemPedidoRepresentation> itens) {
}
