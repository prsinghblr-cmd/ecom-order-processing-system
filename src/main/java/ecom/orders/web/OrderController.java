package ecom.orders.web;

import ecom.orders.domain.Order;
import ecom.orders.domain.OrderStatus;
import ecom.orders.dto.CancelOrderRequest;
import ecom.orders.dto.CreateOrderRequest;
import ecom.orders.dto.OrderResponse;
import ecom.orders.exception.OrderCancellationException;
import ecom.orders.kafka.KafkaOrderProducer;
import ecom.orders.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus; // Import HttpStatus
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Objects;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final KafkaOrderProducer producer;

    public OrderController(OrderService orderService, KafkaOrderProducer producer) {
        this.orderService = orderService;
        this.producer = producer;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request) {
        Order order = orderService.create(request);
        producer.publishOrderCreated(order);
        URI location = URI.create("/api/orders/" + order.getId());
        return ResponseEntity.created(Objects.requireNonNull(location))
                .body(OrderResponse.from(order));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> get(@PathVariable String id) {
        Optional<Order> found = orderService.getById(id);
        return found.map(order -> ResponseEntity.ok(OrderResponse.from(order)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<?> list(
        // Accepts an optional query parameter "?status=PROCESSING"
        @RequestParam(required = false) String status) {

        // 1. Convert the incoming String status to an Optional<String> and handle case-insensitivity
        Optional<String> statusString = Optional.ofNullable(status)
                .map(String::toUpperCase);

        // 2. Initialize the status filter as an empty Optional of the correct type
        Optional<OrderStatus> statusFilter = Optional.empty();

        if (statusString.isPresent()) {
            try {
                // If status is present, convert it and check validity
                OrderStatus orderStatus = OrderStatus.valueOf(statusString.get());
                statusFilter = Optional.of(orderStatus);
            } catch (IllegalArgumentException e) {
                // If invalid status string, return a 400 Bad Request
                // Note: Ensure OrderStatus is an enum in ecom.orders.domain
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Invalid order status: " + status + ". Allowed values are: CREATED, PENDING, PROCESSING, COMPLETED, SHIPPED, DELIVERED, CANCELLED, FAILED");
            }
        }

        // Call the updated service layer method
        List<OrderResponse> responses = orderService.list(statusFilter).stream()
                .map(OrderResponse::from)
                .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }
    
    /**
     * API to cancel an order, strictly enforced to only work when status is PENDING.
     * Maps to: PUT /api/orders/{id}/cancel
     */
    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelOrder(
        @PathVariable String id,
        @Valid @RequestBody CancelOrderRequest request) {

        try {
            Order updatedOrder = orderService.cancelOrderIfPending(id, request.getReason());
            producer.publishOrderCreated(updatedOrder);
            return ResponseEntity.ok(OrderResponse.from(updatedOrder));
        } catch (OrderCancellationException e) {
            // Manual exception handling for a more descriptive 400 Bad Request response body
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Order cancellation failed: " + e.getMessage());
        }
    }
}