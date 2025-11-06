package ecom.orders.service;

import ecom.orders.domain.Order;
import ecom.orders.domain.OrderItem;
import ecom.orders.domain.OrderStatus;
import ecom.orders.dto.CreateOrderRequest;
import ecom.orders.exception.OrderCancellationException;
import ecom.orders.repository.OrderRepository;
import lombok.RequiredArgsConstructor; 
import lombok.extern.slf4j.Slf4j; 
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; 

import java.time.Instant; 
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor 
@Transactional 
@Slf4j
public class OrderService {

    private final OrderRepository repository;

    public Order create(CreateOrderRequest request) {
        List<OrderItem> items = request.getItems().stream().map(i ->
                new OrderItem(i.getSku(), i.getName(), i.getQuantity(), i.getUnitPrice())
        ).collect(Collectors.toList());
        String idempotencyId = UUID.randomUUID().toString();
        
        Order order = new Order(request.getCustomerId(), items, idempotencyId); 
        return repository.save(order);
    }
    
    public Optional<Order> getById(String id) {
        return repository.findById(Objects.requireNonNull(id));
    }

    @Transactional(readOnly = true)
    public List<Order> list(Optional<OrderStatus> status) {
        if (status.isPresent()) {
            // Calls the optimized repository method that uses @EntityGraph to JOIN FETCH items
            return repository.findByStatus(status.get());
        }
        // Calls the optimized repository method that uses @EntityGraph to JOIN FETCH items
        return repository.findAll();
    }



    public void updateStatusFromEvent(String orderId, String newStatus, Instant eventTime) {
        Optional<Order> optionalOrder = repository.findById(Objects.requireNonNull(orderId));

        if (optionalOrder.isEmpty()) {
            log.warn("Attempted to update status for non-existent Order ID: {}", orderId);
            return;
        }

        Order order = optionalOrder.get();
        
        OrderStatus currentStatus = order.getStatus(); 
        
        OrderStatus incomingStatus = OrderStatus.valueOf(newStatus);

        // 1. DEDUPLICATION/ORDERING CHECK
        // If the incoming event time is before or the same as the last successful update, ignore it.
        if (eventTime.isBefore(order.getLastUpdatedEventTime())) {
            log.warn("Discarding out-of-order or duplicate event for ID {}. Incoming status: {} at {}. Current status: {} at {}.",
                    orderId, incomingStatus, eventTime, currentStatus, order.getLastUpdatedEventTime());
            return;
        }
        
        // 2. VALIDATION (isFinal() check)
        if (currentStatus.isFinal()) { 
             log.warn("Order {} is already in a final state ({}); ignoring status update to {}.",
                    orderId, currentStatus, incomingStatus);
             return;
        }

        // 3. PERSISTENCE
        order.setStatus(incomingStatus);
        // Update the tracking time to prevent processing older events later
        order.setLastUpdatedEventTime(eventTime); 
        repository.save(order);
        
        log.info("Successfully updated Order {} status from {} to {} based on event at {}",
                orderId, currentStatus, incomingStatus, eventTime);
    }

    /**
     * Cancels an order, strictly enforced to only work when status is PENDING.
     * * @param id The ID of the order to cancel.
     * @param reason The reason for cancellation.
     * @return The updated Order object.
     * @throws OrderCancellationException if the order cannot be found or is not in PENDING status.
     */
    public Order cancelOrderIfPending(String id, String reason) {
        Order order = repository.findById(id)
            .orElseThrow(() -> new OrderCancellationException("Order not found with ID: " + id));

        // BUSINESS RULE: Only allow cancellation if the status is PENDING.
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new OrderCancellationException(
                String.format("Order ID %s cannot be cancelled. Current status is %s, but must be %s.", 
                    id, order.getStatus(), OrderStatus.PENDING)
            );
        }
        order.setStatus(OrderStatus.CANCELLED);
        order.setLastUpdatedEventTime(Instant.now()); // Update time for idempotency check
        Order cancelledOrder = repository.save(order);
        return cancelledOrder;
    }
}