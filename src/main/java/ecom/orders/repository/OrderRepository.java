package ecom.orders.repository;

import ecom.orders.domain.Order;
import ecom.orders.domain.OrderStatus;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, String> {
    /**
     * Find an order by its unique idempotency ID.
     * Used to prevent duplicate order creation.
     */
    Optional<Order> findByIdempotencyId(String idempotencyId);

    /**
     * Fetch all orders with their items.
     */
    @EntityGraph(attributePaths = "items")
    @NonNull
    List<Order> findAll();

    /**
     * Fetch orders by status with their items.
     */
    @EntityGraph(attributePaths = "items")
    @NonNull
    List<Order> findByStatus(OrderStatus status);
}

