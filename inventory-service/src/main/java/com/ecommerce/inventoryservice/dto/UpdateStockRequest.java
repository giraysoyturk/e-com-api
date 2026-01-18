package com.ecommerce.inventoryservice.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

@Data
public class UpdateStockRequest {
    @Positive(message = "Stock must be positive")
    private Integer stock;
}
