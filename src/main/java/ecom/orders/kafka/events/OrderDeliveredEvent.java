package ecom.orders.kafka.events;


import java.time.Instant;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@EqualsAndHashCode(callSuper = true) // Added for inheritance
@Data
@NoArgsConstructor
public class OrderDeliveredEvent extends BaseOrderEvent {
    Instant deliveredAt;

    @Builder // Custom builder for all fields including inherited ones
    public OrderDeliveredEvent(String id, Instant eventTime, String status, String idempotencyId, Instant deliveredAt) {
        super(id, status, eventTime, idempotencyId);
        this.deliveredAt = deliveredAt;
        
    }
}