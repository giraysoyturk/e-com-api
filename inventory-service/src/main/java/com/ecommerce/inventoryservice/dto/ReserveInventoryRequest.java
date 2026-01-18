package com.ecommerce.inventoryservice.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

@Data
public class ReserveInventoryRequest {
    @NotBlank(message = "Product ID is required")
    private String productId;
    
    @Positive(message = "Quantity must be positive")
    private Integer quantity;
    
    @NotBlank(message = "Order ID is required")
    private String orderId;
}
