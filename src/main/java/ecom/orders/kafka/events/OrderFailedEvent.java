package ecom.orders.kafka.events;

import lombok.*;
import java.time.Instant;

@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
public class OrderFailedEvent extends BaseOrderEvent {
    private String reason;
    private Instant failedAt;

    @Builder
    public OrderFailedEvent(String id, String reason, String status, Instant eventTime, Instant failedAt, String idempotencyId) {
        super(id, status, eventTime, idempotencyId);
        this.reason = reason;
        this.failedAt = failedAt;
    }
}