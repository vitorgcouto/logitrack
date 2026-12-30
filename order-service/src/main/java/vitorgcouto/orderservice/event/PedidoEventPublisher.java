package vitorgcouto.orderservice.event;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;
import vitorgcouto.orderservice.entity.Pedido;

import java.time.LocalDateTime;

/** Publica os eventos do pedido no Kafka (JSON em texto). */
@Component
public class PedidoEventPublisher {

    public static final String TOPICO_CRIADO = "order-created";
    public static final String TOPICO_STATUS = "order-status-changed";
    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    private final KafkaTemplate<String, String> kafka;

    public PedidoEventPublisher(KafkaTemplate<String, String> kafka) {
        this.kafka = kafka;
    }

    public void pedidoCriado(Pedido p) {
        var evento = new OrderCreatedEvent(p.getId(), p.getUsuarioId(), p.getProduto(), p.getEndereco(),
                p.getCriadaEm().toString());
        kafka.send(TOPICO_CRIADO, String.valueOf(p.getId()), MAPPER.writeValueAsString(evento));
    }

    public void statusAlterado(Pedido p) {
        var evento = new OrderStatusChangedEvent(p.getId(), p.getUsuarioId(), p.getStatus().name(),
                LocalDateTime.now().toString());
        kafka.send(TOPICO_STATUS, String.valueOf(p.getId()), MAPPER.writeValueAsString(evento));
    }
}
