package ecom.orders.kafka.events;

import lombok.*;
import java.time.Instant;

@EqualsAndHashCode(callSuper = true) // Added for inheritance
@Data
@NoArgsConstructor
public class OrderShippedEvent extends BaseOrderEvent {
    private String trackingNumber;
    private Instant shippedAt;
    // 'id' and 'status' are in BaseOrderEvent

    @Builder // Custom builder for all fields including inherited ones
    public OrderShippedEvent(String id, String trackingNumber, String status, Instant shippedAt, String idempotencyId, Instant eventTime) {
        super(id, status, eventTime, idempotencyId);
        this.shippedAt = shippedAt;
        this.trackingNumber = trackingNumber;
    }
}