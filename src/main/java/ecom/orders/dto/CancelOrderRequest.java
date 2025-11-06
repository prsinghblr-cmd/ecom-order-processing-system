package ecom.orders.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

@Data
public class CancelOrderRequest {
    @NotBlank(message = "Cancellation reason is required")
    private String reason;
}
