package com.ecommerce.inventoryservice.service;

import com.ecommerce.inventoryservice.model.Inventory;
import com.ecommerce.inventoryservice.model.Reservation;
import com.ecommerce.inventoryservice.repository.InventoryRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {
    
    private final InventoryRepository inventoryRepository;
    private final RabbitTemplate rabbitTemplate;
    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;
    
    public void createInventory(String productId, Integer stock) {
        Inventory inventory = new Inventory();
        inventory.setProductId(productId);
        inventory.setStock(stock);
        inventory.calculateAvailable();
        inventoryRepository.save(inventory);
    }
    
    public Inventory getByProductId(String productId) {
        String cacheKey = "inventory:" + productId;
        
        try {
            String cached = redisTemplate.opsForValue().get(cacheKey);
            if (cached != null) {
                return objectMapper.readValue(cached, Inventory.class);
            }
        } catch (Exception e) {
            log.warn("Failed to get from cache", e);
        }
        
        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseGet(() -> {
                    Inventory newInv = new Inventory();
                    newInv.setProductId(productId);
                    newInv.calculateAvailable();
                    return inventoryRepository.save(newInv);
                });
        
        try {
            String json = objectMapper.writeValueAsString(inventory);
            redisTemplate.opsForValue().set(cacheKey, json, 5, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.warn("Failed to cache inventory", e);
        }
        
        return inventory;
    }
    
    public Inventory reserveInventory(String productId, Integer quantity, String orderId) {
        Inventory inventory = getByProductId(productId);
        
        if (inventory.getAvailable() < quantity) {
            throw new RuntimeException("Insufficient stock available");
        }
        
        Reservation reservation = new Reservation(orderId, quantity, LocalDateTime.now(), LocalDateTime.now().plusMinutes(15));
        inventory.getReservations().add(reservation);
        inventory.setReserved(inventory.getReserved() + quantity);
        inventory.calculateAvailable();
        inventory.setUpdatedAt(LocalDateTime.now());
        
        Inventory savedInventory = inventoryRepository.save(inventory);
        invalidateCache(productId);
        
        publishInventoryUpdated(savedInventory);
        checkLowStock(savedInventory);
        
        return savedInventory;
    }
    
    public Inventory releaseInventory(String productId, String orderId) {
        Inventory inventory = getByProductId(productId);
        
        List<Reservation> toRemove = inventory.getReservations().stream()
                .filter(r -> r.getOrderId().equals(orderId))
                .collect(Collectors.toList());
        
        int releasedQuantity = toRemove.stream()
                .mapToInt(Reservation::getQuantity)
                .sum();
        
        inventory.getReservations().removeAll(toRemove);
        inventory.setReserved(Math.max(0, inventory.getReserved() - releasedQuantity));
        inventory.calculateAvailable();
        inventory.setUpdatedAt(LocalDateTime.now());
        
        Inventory savedInventory = inventoryRepository.save(inventory);
        invalidateCache(productId);
        
        publishInventoryUpdated(savedInventory);
        
        return savedInventory;
    }
    
    public Inventory updateStock(String productId, Integer newStock) {
        Inventory inventory = getByProductId(productId);
        inventory.setStock(newStock);
        inventory.calculateAvailable();
        inventory.setUpdatedAt(LocalDateTime.now());
        
        Inventory savedInventory = inventoryRepository.save(inventory);
        invalidateCache(productId);
        
        publishInventoryUpdated(savedInventory);
        checkLowStock(savedInventory);
        
        return savedInventory;
    }
    
    @Scheduled(fixedRate = 60000)
    public void cleanupExpiredReservations() {
        LocalDateTime now = LocalDateTime.now();
        List<Inventory> inventoriesWithExpired = inventoryRepository.findByExpiredReservations(now);
        
        for (Inventory inventory : inventoriesWithExpired) {
            List<Reservation> expired = inventory.getReservations().stream()
                    .filter(r -> r.getExpiresAt().isBefore(now))
                    .collect(Collectors.toList());
            
            if (!expired.isEmpty()) {
                int expiredQuantity = expired.stream()
                        .mapToInt(Reservation::getQuantity)
                        .sum();
                
                inventory.getReservations().removeAll(expired);
                inventory.setReserved(Math.max(0, inventory.getReserved() - expiredQuantity));
                inventory.calculateAvailable();
                inventory.setUpdatedAt(now);
                
                inventoryRepository.save(inventory);
                invalidateCache(inventory.getProductId());
                
                log.info("Released {} expired reservations for product {}", expiredQuantity, inventory.getProductId());
            }
        }
    }
    
    private void publishInventoryUpdated(Inventory inventory) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("productId", inventory.getProductId());
            event.put("stock", inventory.getStock());
            event.put("reserved", inventory.getReserved());
            event.put("available", inventory.getAvailable());
            rabbitTemplate.convertAndSend("inventory.updated", event);
        } catch (Exception e) {
            log.error("Failed to publish inventory.updated event", e);
        }
    }
    
    private void checkLowStock(Inventory inventory) {
        if (inventory.getAvailable() <= inventory.getLowStockThreshold()) {
            try {
                Map<String, Object> event = new HashMap<>();
                event.put("productId", inventory.getProductId());
                event.put("available", inventory.getAvailable());
                event.put("threshold", inventory.getLowStockThreshold());
                rabbitTemplate.convertAndSend("inventory.low_stock", event);
                log.warn("Low stock alert for product {}: {} available", inventory.getProductId(), inventory.getAvailable());
            } catch (Exception e) {
                log.error("Failed to publish inventory.low_stock event", e);
            }
        }
    }
    
    private void invalidateCache(String productId) {
        try {
            redisTemplate.delete("inventory:" + productId);
        } catch (Exception e) {
            log.warn("Failed to invalidate cache", e);
        }
    }
}
