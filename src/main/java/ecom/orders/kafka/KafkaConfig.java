package ecom.orders.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaConfig {
    
    // Default partitions and replication factor for production readiness
    private static final int DEFAULT_PARTITIONS = 3;
    private static final short DEFAULT_REPLICAS = 3; 

    @Bean
    public NewTopic orderCreatedTopic(@Value("${app.kafka.topics.order-created}") String name) {
        return new NewTopic(name, DEFAULT_PARTITIONS, DEFAULT_REPLICAS);
    }
    
    
    @Bean
    public NewTopic orderPendingTopic(@Value("${app.kafka.topics.order-pending}") String name) {
        return new NewTopic(name, DEFAULT_PARTITIONS, DEFAULT_REPLICAS);
    }
    
    @Bean
    public NewTopic orderProcessingTopic(@Value("${app.kafka.topics.order-processing}") String name) {
        return new NewTopic(name, DEFAULT_PARTITIONS, DEFAULT_REPLICAS);
    }
    
    @Bean
    public NewTopic orderCompletedTopic(@Value("${app.kafka.topics.order-completed}") String name) {
        return new NewTopic(name, DEFAULT_PARTITIONS, DEFAULT_REPLICAS);
    }

    @Bean
    public NewTopic orderShippedTopic(@Value("${app.kafka.topics.order-shipped}") String name) {
        return new NewTopic(name, DEFAULT_PARTITIONS, DEFAULT_REPLICAS);
    }
    
    @Bean
    public NewTopic orderDeliveredTopic(@Value("${app.kafka.topics.order-delivered}") String name) {
        return new NewTopic(name, DEFAULT_PARTITIONS, DEFAULT_REPLICAS);
    }

    @Bean
    public NewTopic orderCancelledTopic(@Value("${app.kafka.topics.order-cancelled}") String name) {
        return new NewTopic(name, DEFAULT_PARTITIONS, DEFAULT_REPLICAS);
    }

    @Bean
    public NewTopic orderFailedTopic(@Value("${app.kafka.topics.order-failed}") String name) {
        return new NewTopic(name, DEFAULT_PARTITIONS, DEFAULT_REPLICAS);
    }
}