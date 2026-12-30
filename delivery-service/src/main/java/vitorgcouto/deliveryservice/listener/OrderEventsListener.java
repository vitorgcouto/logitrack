package vitorgcouto.deliveryservice.listener;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;
import vitorgcouto.deliveryservice.event.OrderCreatedEvent;
import vitorgcouto.deliveryservice.event.OrderStatusChangedEvent;
import vitorgcouto.deliveryservice.service.EntregaService;

/** Consome os eventos que o order-service publica no Kafka. */
@Component
public class OrderEventsListener {

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    private final EntregaService service;

    public OrderEventsListener(EntregaService service) {
        this.service = service;
    }

    @KafkaListener(topics = "order-created")
    public void pedidoCriado(String json) {
        service.atribuir(MAPPER.readValue(json, OrderCreatedEvent.class));
    }

    @KafkaListener(topics = "order-status-changed")
    public void statusAlterado(String json) {
        service.atualizarPorStatus(MAPPER.readValue(json, OrderStatusChangedEvent.class));
    }
}
