package com.ecommerce.inventoryservice.listener;

import com.ecommerce.inventoryservice.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProductEventListener {
    
    private final InventoryService inventoryService;
    
    @RabbitListener(queues = "product.created")
    public void handleProductCreated(Map<String, Object> productData) {
        try {
            String productId = (String) productData.get("productId");
            Integer stock = productData.containsKey("stock") ? ((Number) productData.get("stock")).intValue() : 0;
            inventoryService.createInventory(productId, stock);
            log.info("Created inventory for product: {}", productId);
        } catch (Exception e) {
            log.error("Error handling product.created event", e);
        }
    }
}
