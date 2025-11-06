package ecom.orders.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate; // NEW: Import for @PreUpdate
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "orders", uniqueConstraints = {
    // Add unique constraint to ensure no two orders have the same idempotencyId
    @UniqueConstraint(columnNames = {"idempotencyId"})
})
public class Order {
    @Id
    private String id;

    @Column(nullable = false)
    private String idempotencyId;

    @Column(nullable = false)
    private String customerId;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    @Column(nullable = false, precision = 19, scale = 2) // Added precision/scale for consistency
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    @Column(nullable = false)
    private Instant createdAt;
    
    @Column(nullable = false)
    private Instant lastUpdatedEventTime; 

    public Order() {
    }

    public Order(String customerId, List<OrderItem> items, String idempotencyId) {
        this.id = UUID.randomUUID().toString();
        this.customerId = customerId;
        this.idempotencyId = idempotencyId; 
        if (items != null) {
            items.forEach(this::addItem);
        }
        
        this.status = OrderStatus.CREATED;
        this.createdAt = Instant.now();
        this.lastUpdatedEventTime = this.createdAt;
    }

    @PrePersist
    @PreUpdate 
    public void prePersistAndPreUpdate() {
        if (this.id == null) this.id = UUID.randomUUID().toString();
        if (this.idempotencyId == null) this.idempotencyId = UUID.randomUUID().toString();
        if (this.createdAt == null) this.createdAt = Instant.now();
        if (this.status == null) this.status = OrderStatus.CREATED;
        
       
        this.totalAmount = calculateTotalAmount(); 
        
        // Ensure the event time field is initialized
        if (this.lastUpdatedEventTime == null) this.lastUpdatedEventTime = this.createdAt; 
    }

    public void addItem(OrderItem item) {
        item.setOrder(this);
        this.items.add(item);
    }

    // --- Getters and Setters ---

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getIdempotencyId() { return idempotencyId; }
    public void setIdempotencyId(String idempotencyId) { this.idempotencyId = idempotencyId; }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) {
        this.items.clear();
        if (items != null) items.forEach(this::addItem);
    }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    
    public Instant getLastUpdatedEventTime() { return lastUpdatedEventTime; }
    public void setLastUpdatedEventTime(Instant lastUpdatedEventTime) { this.lastUpdatedEventTime = lastUpdatedEventTime; }

    public BigDecimal calculateTotalAmount() {
        if (items == null) return BigDecimal.ZERO;
        return items.stream()
                .map(OrderItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Order order = (Order) o;
        return Objects.equals(id, order.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}