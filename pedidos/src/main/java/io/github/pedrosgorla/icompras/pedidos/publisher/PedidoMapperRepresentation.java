package io.github.pedrosgorla.icompras.pedidos.publisher;

import io.github.pedrosgorla.icompras.pedidos.model.Pedido;
import io.github.pedrosgorla.icompras.pedidos.publisher.representation.PedidoRepresentation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PedidoMapperRepresentation {

    @Mapping(source = "codigo",  target = "codigo")
    @Mapping(source = "codigoCliente",  target = "codigoCliente")
    @Mapping(source = "clienteRepresentation.nome",  target = "nome")
    @Mapping(source = "clienteRepresentation.cpf",  target = "cpf")
    @Mapping(source = "clienteRepresentation.logradouro",  target = "logradouro")
    @Mapping(source = "clienteRepresentation.numero",  target = "numero")
    @Mapping(source = "clienteRepresentation.bairro",  target = "bairro")
    @Mapping(source = "clienteRepresentation.email",  target = "email")
    @Mapping(source = "clienteRepresentation.telefone",  target = "telefone")
    @Mapping(source = "dataPedido",  target = "dataPedido", dateFormat = "yyyy-MM-dd")
    @Mapping(source = "total",  target = "total")
    @Mapping(source = "status",  target = "status")
    @Mapping(source = "itens",  target = "itens")
    PedidoRepresentation map(Pedido pedido);
}
