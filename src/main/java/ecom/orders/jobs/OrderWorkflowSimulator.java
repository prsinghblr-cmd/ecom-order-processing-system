package ecom.orders.jobs;

import ecom.orders.kafka.events.BaseOrderEvent;
import ecom.orders.kafka.events.OrderCompletedEvent;
import ecom.orders.kafka.events.OrderCreatedEvent;
import ecom.orders.kafka.events.OrderDeliveredEvent;
import ecom.orders.kafka.events.OrderFailedEvent;
import ecom.orders.kafka.events.OrderPendingEvent;
import ecom.orders.kafka.events.OrderProcessingEvent;
import ecom.orders.kafka.events.OrderShippedEvent;
import ecom.orders.domain.OrderStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Random;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderWorkflowSimulator {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final Random random = new Random();

    // Topics injected from application.yml
    @Value("${app.kafka.topics.order-pending}")
    private String orderPendingTopic;
    @Value("${app.kafka.topics.order-processing}")
    private String orderProcessingTopic;
    @Value("${app.kafka.topics.order-completed}")
    private String orderCompletedTopic;
    @Value("${app.kafka.topics.order-shipped}")
    private String orderShippedTopic;
    @Value("${app.kafka.topics.order-delivered}")
    private String orderDeliveredTopic;
    @Value("${app.kafka.topics.order-cancelled}")
    private String orderCancelledTopic;
    @Value("${app.kafka.topics.order-failed}")
    private String orderFailedTopic;

    private void publishEvent(String topic, BaseOrderEvent event) {
        kafkaTemplate.send(topic, event.getId(), event);
    }
    
    /* -------------------------------------------------
     * SIMULATOR LISTENERS (Input)
     * ------------------------------------------------- */
    
    @KafkaListener(topics = "${app.kafka.topics.order-created}", groupId = "simulator-group")
    @Async
    public void onOrderCreated(@Payload OrderCreatedEvent event) {
        log.info("[Workflow Simulator] Received CREATED id={}", event.getId());
        sleep(200);
        publishPending(event);
    }

    @KafkaListener(topics = "${app.kafka.topics.order-pending}", groupId = "simulator-group")
    @Async
    public void onOrderPending(@Payload OrderPendingEvent event) {
        log.info("[Workflow Simulator] Received PENDING id={} status={}", event.getId(), event.getStatus());
        sleep(300000);
        
        if (random.nextInt(100) < 5) {
            publishFailed(event, "Payment authorization failed during PENDING phase.");
        } else {
            publishProcessing(event);
        }
    }

    @KafkaListener(topics = "${app.kafka.topics.order-processing}", groupId = "simulator-group")
    @Async
    public void onOrderProcessing(@Payload OrderProcessingEvent event) {
        log.info("[Workflow Simulator] Received PROCESSING id={} status={}", event.getId(), event.getStatus());
        sleep(500); 

        if (random.nextInt(100) < 5) {
            publishFailed(event, "Inventory check failed during processing.");
        } else {
            publishCompleted(event); 
        }
    }

    @KafkaListener(topics = "${app.kafka.topics.order-completed}", groupId = "simulator-group")
    @Async
    public void onOrderCompleted(@Payload OrderCompletedEvent event) {
        log.info("[Workflow Simulator] Received COMPLETED id={} status={}", event.getId(), event.getStatus());
        sleep(500); 
        publishShipped(event); 
    }
    
    @KafkaListener(topics = "${app.kafka.topics.order-shipped}", groupId = "simulator-group")
    @Async
    public void onOrderShipped(@Payload OrderShippedEvent event) {
        log.info("[Workflow Simulator] Received SHIPPED id={} status={}", event.getId(), event.getStatus());
        sleep(1000); 
        publishDelivered(event);
    }

    // No listener needed for DELIVERED, FAILED, CANCELLED as they are final states.

    /* -------------------------------------------------
     * PUBLISHING METHODS
     * ------------------------------------------------- */

    private void publishPending(BaseOrderEvent base) {
        var event = OrderPendingEvent.builder().id(base.getId()).status(OrderStatus.PENDING.name()).eventTime(Instant.now()).build();
        publishEvent(orderPendingTopic, event);
        log.info("→ Published OrderPendingEvent for id={}", base.getId());
    }
    
    private void publishProcessing(BaseOrderEvent base) {
        var event = OrderProcessingEvent.builder().id(base.getId()).status(OrderStatus.PROCESSING.name()).eventTime(Instant.now()).build();
        publishEvent(orderProcessingTopic, event);
        log.info("→ Published OrderProcessingEvent for id={}", base.getId());
    }
    
    private void publishCompleted(BaseOrderEvent base) {
        var event = OrderCompletedEvent.builder()
                .id(base.getId())
                .status(OrderStatus.COMPLETED.name())
                .eventTime(Instant.now())
                .completedAt(Instant.now())
                .build();
        publishEvent(orderCompletedTopic, event);
        log.info("→ Published OrderCompletedEvent for id={}", base.getId());
    }
    
    private void publishShipped(BaseOrderEvent base) {
        // Assume you have logic to generate a tracking number
        String trackingNumber = "TRK" + base.getId().substring(0, 8).toUpperCase();
        var event = OrderShippedEvent.builder()
                .id(base.getId())
                .status(OrderStatus.SHIPPED.name())
                .eventTime(Instant.now())
                .trackingNumber(trackingNumber)
                .build();
        publishEvent(orderShippedTopic, event);
        log.info("→ Published OrderShippedEvent for id={}", base.getId());
    }
    
    private void publishDelivered(BaseOrderEvent base) {
        var event = OrderDeliveredEvent.builder()
                .id(base.getId())
                .status(OrderStatus.DELIVERED.name())
                .eventTime(Instant.now())
                .deliveredAt(Instant.now())
                .build();
        publishEvent(orderDeliveredTopic, event);
        log.info("→ Published OrderDeliveredEvent for id={}", base.getId());
    }


    private void publishFailed(BaseOrderEvent base, String reason) {
        var event = OrderFailedEvent.builder()
                .id(base.getId())
                .status(OrderStatus.FAILED.name())
                .reason(reason)
                .eventTime(Instant.now())
                .failedAt(Instant.now())
                .build();
        publishEvent(orderFailedTopic, event);
        log.error("→ Published OrderFailedEvent for id={} reason={}", base.getId(), reason);
    }
    
    /* -------------------------------------------------
     * UTILITIES
     * ------------------------------------------------- */
    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}