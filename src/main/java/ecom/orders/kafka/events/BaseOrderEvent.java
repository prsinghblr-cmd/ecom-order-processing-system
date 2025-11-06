package ecom.orders.kafka.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.Instant;

/**
 * Common base class for all Order domain events.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public abstract class BaseOrderEvent implements Serializable {
    private String id;          // Order ID
    private String status;      // Current order status
    private Instant eventTime;  // Timestamp of event
    private String idempotencyId; // Unique ID for idempotency (e.g., UUID)
}