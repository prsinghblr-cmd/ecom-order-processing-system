package ecom.orders.kafka;

import ecom.orders.kafka.events.*;
import ecom.orders.service.OrderService; 
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment; // NEW
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class KafkaOrderConsumer {

    private static final Logger log = LoggerFactory.getLogger(KafkaOrderConsumer.class);
    
    private final OrderService orderService; // Injected dependency

    @KafkaListener(topics = "${app.kafka.topics.order-pending}", groupId = "${spring.kafka.consumer.group-id}")
    public void onOrderPending(@Payload OrderPendingEvent event, Acknowledgment ack) {
        log.info("[DB CONSUMER] Consumed OrderPendingEvent id={} status={}", event.getId(), event.getStatus());
        
        try {
            orderService.updateStatusFromEvent(event.getId(), event.getStatus(), event.getEventTime());
            ack.acknowledge(); 
        } catch (Exception e) {
            log.error("Failed to process OrderPendingEvent for id={}. Will re-deliver.", event.getId(), e);
            throw new RuntimeException(e); // Throw to trigger re-delivery attempt
        }
    }

    @KafkaListener(topics = "${app.kafka.topics.order-processing}", groupId = "${spring.kafka.consumer.group-id}")
    public void onOrderProcessing(@Payload OrderProcessingEvent event, Acknowledgment ack) {
        log.info("[DB CONSUMER] Consumed OrderProcessingEvent id={} status={}", event.getId(), event.getStatus());
        
        try {
            orderService.updateStatusFromEvent(event.getId(), event.getStatus(), event.getEventTime());
            ack.acknowledge();
        } catch (Exception e) {
            log.error("Failed to process OrderProcessingEvent for id={}. Will re-deliver.", event.getId(), e);
            throw new RuntimeException(e);
        }
    }

    @KafkaListener(topics = "${app.kafka.topics.order-completed}", groupId = "${spring.kafka.consumer.group-id}")
    public void onOrderCompleted(@Payload OrderCompletedEvent event, Acknowledgment ack) {
        log.info("[DB CONSUMER] Consumed OrderCompletedEvent id={} status={}", event.getId(), event.getStatus());
        
        try {
            orderService.updateStatusFromEvent(event.getId(), event.getStatus(), event.getEventTime());
            ack.acknowledge();
        } catch (Exception e) {
            log.error("Failed to process OrderCompletedEvent for id={}. Will re-deliver.", event.getId(), e);
            throw new RuntimeException(e);
        }
    }

    @KafkaListener(topics = "${app.kafka.topics.order-shipped}", groupId = "${spring.kafka.consumer.group-id}")
    public void onOrderShipped(@Payload OrderShippedEvent event, Acknowledgment ack) {
        log.info("[DB CONSUMER] Consumed OrderShippedEvent id={} tracking={}", event.getId(), event.getTrackingNumber());
        
        try {
            orderService.updateStatusFromEvent(event.getId(), event.getStatus(), event.getEventTime());
            ack.acknowledge();
        } catch (Exception e) {
            log.error("Failed to process OrderShippedEvent for id={}. Will re-deliver.", event.getId(), e);
            throw new RuntimeException(e);
        }
    }

    @KafkaListener(topics = "${app.kafka.topics.order-delivered}", groupId = "${spring.kafka.consumer.group-id}")
    public void onOrderDelivered(@Payload OrderDeliveredEvent event, Acknowledgment ack) {
        log.info("[DB CONSUMER] Consumed OrderDeliveredEvent id={} deliveredAt={}", event.getId(), event.getDeliveredAt());
        
        try {
            orderService.updateStatusFromEvent(event.getId(), event.getStatus(), event.getEventTime());
            ack.acknowledge();
        } catch (Exception e) {
            log.error("Failed to process OrderDeliveredEvent for id={}. Will re-deliver.", event.getId(), e);
            throw new RuntimeException(e);
        }
    }

    @KafkaListener(topics = "${app.kafka.topics.order-cancelled}", groupId = "${spring.kafka.consumer.group-id}")
    public void onOrderCancelled(@Payload OrderCancelledEvent event, Acknowledgment ack) {
        log.warn("[DB CONSUMER] Consumed OrderCancelledEvent id={} reason={}", event.getId(), event.getReason());
        
        try {
            orderService.updateStatusFromEvent(event.getId(), event.getStatus(), event.getEventTime());
            ack.acknowledge();
        } catch (Exception e) {
            log.error("Failed to process OrderCancelledEvent for id={}. Will re-deliver.", event.getId(), e);
            throw new RuntimeException(e);
        }
    }

    @KafkaListener(topics = "${app.kafka.topics.order-failed}", groupId = "${spring.kafka.consumer.group-id}")
    public void onOrderFailed(@Payload OrderFailedEvent event, Acknowledgment ack) {
        log.error("[DB CONSUMER] Consumed OrderFailedEvent id={} reason={}", event.getId(), event.getReason());
        
        try {
            orderService.updateStatusFromEvent(event.getId(), event.getStatus(), event.getEventTime());
            ack.acknowledge();
        } catch (Exception e) {
            log.error("Failed to process OrderFailedEvent for id={}. Will re-deliver.", event.getId(), e);
            throw new RuntimeException(e);
        }
    }
}