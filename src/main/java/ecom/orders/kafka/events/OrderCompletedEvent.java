package ecom.orders.kafka.events;

import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;

@EqualsAndHashCode(callSuper = true) // Added for inheritance
@Data
@NoArgsConstructor
public class OrderCompletedEvent extends BaseOrderEvent {
    private BigDecimal totalAmount;
    private Instant completedAt;
    // 'id' and 'status' are in BaseOrderEvent

    @Builder // Custom builder for all fields including inherited ones
    public OrderCompletedEvent(String id, BigDecimal totalAmount, Instant eventTime, String status, Instant completedAt, String idempotencyId) {
        super(id, status, eventTime, idempotencyId);
        this.totalAmount = totalAmount;
        this.completedAt = completedAt;
    }
}