package ecom.orders.kafka.events;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
public class OrderProcessingEvent extends BaseOrderEvent {
    private Instant processingStartedAt; // Specific field for this event
    private BigDecimal totalAmount;


    @Builder // Custom builder to include inherited fields
    public OrderProcessingEvent(String id, String status, Instant eventTime, String idempotencyId, Instant processingStartedAt, BigDecimal totalAmount) {
        super(id, status, eventTime, idempotencyId); // FIX: Added idempotencyId
        this.processingStartedAt = processingStartedAt;
        this.totalAmount = totalAmount;
    }
}