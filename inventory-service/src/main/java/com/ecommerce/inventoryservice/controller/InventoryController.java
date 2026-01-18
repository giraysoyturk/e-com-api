package com.ecommerce.inventoryservice.controller;

import com.ecommerce.inventoryservice.dto.ReserveInventoryRequest;
import com.ecommerce.inventoryservice.dto.UpdateStockRequest;
import com.ecommerce.inventoryservice.model.Inventory;
import com.ecommerce.inventoryservice.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
// CORS is handled by API Gateway - removed @CrossOrigin annotation
public class InventoryController {
    
    private final InventoryService inventoryService;
    
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "OK");
        response.put("service", "inventory-service");
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{productId}")
    public ResponseEntity<?> getInventory(@PathVariable String productId) {
        try {
            Inventory inventory = inventoryService.getByProductId(productId);
            Map<String, Object> response = new HashMap<>();
            response.put("productId", inventory.getProductId());
            response.put("stock", inventory.getStock());
            response.put("reserved", inventory.getReserved());
            response.put("available", inventory.getAvailable());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }
    
    @PostMapping("/reserve")
    public ResponseEntity<?> reserveInventory(@Valid @RequestBody ReserveInventoryRequest request) {
        try {
            Inventory inventory = inventoryService.reserveInventory(
                    request.getProductId(),
                    request.getQuantity(),
                    request.getOrderId()
            );
            Map<String, String> response = new HashMap<>();
            response.put("message", "Inventory reserved successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PostMapping("/release")
    public ResponseEntity<?> releaseInventory(@RequestBody Map<String, String> request) {
        try {
            String productId = request.get("productId");
            String orderId = request.get("orderId");
            inventoryService.releaseInventory(productId, orderId);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Inventory released successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/{productId}/stock")
    public ResponseEntity<?> updateStock(
            @PathVariable String productId,
            @Valid @RequestBody UpdateStockRequest request) {
        try {
            Inventory inventory = inventoryService.updateStock(productId, request.getStock());
            Map<String, Object> response = new HashMap<>();
            response.put("productId", inventory.getProductId());
            response.put("stock", inventory.getStock());
            response.put("available", inventory.getAvailable());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
