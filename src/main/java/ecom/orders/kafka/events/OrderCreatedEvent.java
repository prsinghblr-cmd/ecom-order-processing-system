package ecom.orders.kafka.events;

import ecom.orders.domain.Order;
import ecom.orders.domain.OrderItem;
import lombok.Data; // Added Lombok for getters/setters/toString on the class itself
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
public class OrderCreatedEvent extends BaseOrderEvent {
    private String customerId;
    private List<Item> items;
    private BigDecimal totalAmount;
    // 'id', 'status', and 'createdAt' as 'eventTime' are in BaseOrderEvent

    public static OrderCreatedEvent from(Order order) {
        OrderCreatedEvent e = new OrderCreatedEvent();
        // Fields from BaseOrderEvent (using setters from @Data)
        e.setId(order.getId());
        e.setStatus(order.getStatus().name()); // Assuming conversion to String status
        e.setEventTime(order.getCreatedAt());
        e.setIdempotencyId(order.getIdempotencyId()); // <--- NEW: Set the IdempotencyId here

        // Fields unique to OrderCreatedEvent
        e.customerId = order.getCustomerId();
        e.items = order.getItems().stream().map(Item::from).collect(Collectors.toList());
        e.totalAmount = order.getTotalAmount();
        return e;
    }

    @Data 
    @NoArgsConstructor 
    public static class Item {
        private String sku;
        private String name;
        private int quantity;
        private BigDecimal unitPrice;

        public static Item from(OrderItem oi) {
            Item i = new Item();
            i.sku = oi.getSku();
            i.name = oi.getName();
            i.quantity = oi.getQuantity();
            i.unitPrice = oi.getUnitPrice();
            return i;
        }
        
    }
}