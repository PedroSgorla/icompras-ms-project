package io.github.pedrosgorla.icompras.pedidos.client;

import io.github.pedrosgorla.icompras.pedidos.model.Pedido;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Slf4j
public class ServiceBancarioClient {

    public String solicitarPagamento(Pedido pedido){
        log.info("Solicitando pagamento para o pedido {}", pedido.getCodigo());
        return UUID.randomUUID().toString();
    }
}
