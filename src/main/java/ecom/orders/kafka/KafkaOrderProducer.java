package ecom.orders.kafka;

import ecom.orders.domain.Order;
import ecom.orders.kafka.events.OrderCreatedEvent;
import ecom.orders.kafka.events.OrderCancelledEvent; // NEW

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import java.util.Objects;

@Component
public class KafkaOrderProducer {

    private static final Logger log = LoggerFactory.getLogger(KafkaOrderProducer.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String orderCreatedTopic;
    private final String orderCancelledTopic; // NEW: Topic for cancellation events

    public KafkaOrderProducer(
            KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${app.kafka.topics.order-created}") String orderCreatedTopic,
            @Value("${app.kafka.topics.order-cancelled}") String orderCancelledTopic) { // FIX: Inject cancelled topic
        this.kafkaTemplate = kafkaTemplate;
        this.orderCreatedTopic = orderCreatedTopic;
        this.orderCancelledTopic = orderCancelledTopic; // FIX: Assign topic
    }

    public void publishOrderCreated(Order order) {
        OrderCreatedEvent event = OrderCreatedEvent.from(order);
        String topic = Objects.requireNonNull(orderCreatedTopic);
        String key = Objects.requireNonNull(event.getId());
        kafkaTemplate.send(topic, key, event).whenComplete((res, ex) -> {
            if (ex != null) {
                log.error("Failed to publish order created event for {}", key, ex);
            } else {
                log.info("Published order created event to topic {} partition {} offset {}",
                        res.getRecordMetadata().topic(),
                        res.getRecordMetadata().partition(),
                        res.getRecordMetadata().offset());
            }
        });
    }

    public void publishOrderCancelled(Order order, String reason) {
        OrderCancelledEvent event = OrderCancelledEvent.builder()
            .id(order.getId())
            .status(order.getStatus().name()) 
            .eventTime(order.getLastUpdatedEventTime()) 
            .idempotencyId(order.getIdempotencyId())
            .reason(reason)
            .cancelledAt(order.getLastUpdatedEventTime())
            .build();
            
        String key = Objects.requireNonNull(order.getId());
        String topic = Objects.requireNonNull(orderCancelledTopic);
        
        kafkaTemplate.send(topic, key, event).whenComplete((res, ex) -> {
            if (ex != null) {
                log.error("Failed to publish order cancelled event for {}", key, ex);
            } else {
                log.info("Published OrderCancelledEvent to topic {} for id={}", topic, key);
            }
        });
    }
}