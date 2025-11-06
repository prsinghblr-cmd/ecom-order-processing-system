package ecom.orders.kafka.events;

import lombok.*;
import java.time.Instant;

@EqualsAndHashCode(callSuper = true) // Added for inheritance
@Data
@NoArgsConstructor
public class OrderCancelledEvent extends BaseOrderEvent {
    private String reason;
    private Instant cancelledAt;
    // 'id' and 'status' are in BaseOrderEvent

    @Builder // Custom builder for all fields including inherited ones
    public OrderCancelledEvent(String id, String reason, Instant eventTime, String status, Instant cancelledAt, String idempotencyId) {
        super(id, status, eventTime, idempotencyId);
        this.reason = reason;
        this.cancelledAt = cancelledAt;
    }
}