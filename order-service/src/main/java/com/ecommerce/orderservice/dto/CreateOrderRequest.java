package com.ecommerce.orderservice.dto;

import com.ecommerce.orderservice.model.ShippingAddress;
import lombok.Data;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

@Data
public class CreateOrderRequest {
    private String userId;
    @NotEmpty(message = "Order items are required")
    private List<OrderItemRequest> items;
    private ShippingAddress shippingAddress;
}
