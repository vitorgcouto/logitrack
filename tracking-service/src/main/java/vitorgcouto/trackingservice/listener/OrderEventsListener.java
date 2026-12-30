package vitorgcouto.trackingservice.listener;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;
import vitorgcouto.trackingservice.event.OrderCreatedEvent;
import vitorgcouto.trackingservice.event.OrderStatusChangedEvent;
import vitorgcouto.trackingservice.service.RastreioService;

@Component
public class OrderEventsListener {

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    private final RastreioService service;

    public OrderEventsListener(RastreioService service) {
        this.service = service;
    }

    @KafkaListener(topics = "order-created")
    public void pedidoCriado(String json) {
        service.registrarCriacao(MAPPER.readValue(json, OrderCreatedEvent.class));
    }

    @KafkaListener(topics = "order-status-changed")
    public void statusAlterado(String json) {
        service.registrarStatus(MAPPER.readValue(json, OrderStatusChangedEvent.class));
    }
}
