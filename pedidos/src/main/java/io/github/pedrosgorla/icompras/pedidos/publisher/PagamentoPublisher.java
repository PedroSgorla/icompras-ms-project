package io.github.pedrosgorla.icompras.pedidos.publisher;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.pedrosgorla.icompras.pedidos.model.Pedido;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PagamentoPublisher {

    private final PedidoMapperRepresentation pedidoMapperRepresentation;
    private final ObjectMapper objectMapper;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Value("${icompras.config.kafka.topics.pedidos-pagos}")
    private String topico;

    public void publisher(Pedido pedido){
        log.info("Publicado pedido pago {}", pedido.getCodigo());

        try {
            var representation = pedidoMapperRepresentation.map(pedido);
            var json =  objectMapper.writeValueAsString(representation);
            kafkaTemplate.send(topico, "dados", json);
        } catch (JsonProcessingException e){
            log.error("Erro ao processar o Json", e);
        } catch (RuntimeException e){
            log.error("Erro ao publicar no topico de pedidos", e);
        }
    }

}
