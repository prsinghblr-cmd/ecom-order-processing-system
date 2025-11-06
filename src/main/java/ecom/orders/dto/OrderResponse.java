package ecom.orders.dto;

import ecom.orders.domain.Order;
import ecom.orders.domain.OrderItem;
import ecom.orders.domain.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

public class OrderResponse {
    private String id;
    private String customerId;
    private List<Item> items;
    private BigDecimal totalAmount;
    private OrderStatus status;
    private Instant createdAt;

    public static OrderResponse from(Order order) {
        OrderResponse r = new OrderResponse();
        r.id = order.getId();
        r.customerId = order.getCustomerId();
        r.items = order.getItems().stream().map(Item::from).collect(Collectors.toList());
        r.totalAmount = order.getTotalAmount();
        r.status = order.getStatus();
        r.createdAt = order.getCreatedAt();
        return r;
    }

    public String getId() { return id; }
    public String getCustomerId() { return customerId; }
    public List<Item> getItems() { return items; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public OrderStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }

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

        public String getSku() { return sku; }
        public String getName() { return name; }
        public int getQuantity() { return quantity; }
        public BigDecimal getUnitPrice() { return unitPrice; }
    }
}


