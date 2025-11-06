package ecom.orders.domain;

public enum OrderStatus {
    CREATED(false),
    PENDING(false),
    PROCESSING(false),
    COMPLETED(false),
    SHIPPED(false),
    DELIVERED(true),  // Final state
    FAILED(true),     // Final state
    CANCELLED(true);  // Final state
   
    private final boolean isFinal;

    OrderStatus(boolean isFinal) {
        this.isFinal = isFinal;
    }

    /**
     * Checks if the order status is a final, terminal state 
     * from which no further transitions are allowed.
     * @return true if the status is DELIVERED, FAILED, or CANCELLED.
     */
    public boolean isFinal() {
        return isFinal;
    }
}