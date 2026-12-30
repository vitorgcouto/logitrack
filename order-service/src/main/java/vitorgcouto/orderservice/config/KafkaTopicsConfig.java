package vitorgcouto.orderservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import vitorgcouto.orderservice.event.PedidoEventPublisher;

@Configuration
public class KafkaTopicsConfig {

    @Bean
    public NewTopic orderCreatedTopic() {
        return TopicBuilder.name(PedidoEventPublisher.TOPICO_CRIADO).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic orderStatusChangedTopic() {
        return TopicBuilder.name(PedidoEventPublisher.TOPICO_STATUS).partitions(1).replicas(1).build();
    }
}
