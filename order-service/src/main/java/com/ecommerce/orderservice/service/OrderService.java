package com.ecommerce.orderservice.service;

import com.ecommerce.orderservice.dto.*;
import com.ecommerce.orderservice.model.*;
import com.ecommerce.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final RabbitTemplate rabbitTemplate;
    private final WebClient productServiceClient;
    private final WebClient inventoryServiceClient;
    private final WebClient paymentServiceClient;
    
    public Order createOrder(CreateOrderRequest request, String userId) {
        List<OrderItem> validatedItems = new ArrayList<>();
        double totalAmount = 0.0;
        
        // Validate products and check inventory
        for (OrderItemRequest item : request.getItems()) {
            // Get product details
            Map<String, Object> productData = productServiceClient.get()
                    .uri("/products/" + item.getProductId())
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            
            if (productData == null || !productData.containsKey("product")) {
                throw new RuntimeException("Product not found: " + item.getProductId());
            }
            
            Map<String, Object> product = (Map<String, Object>) productData.get("product");
            
            // Check inventory
            InventoryResponse inventory = inventoryServiceClient.get()
                    .uri("/inventory/" + item.getProductId())
                    .retrieve()
                    .bodyToMono(InventoryResponse.class)
                    .block();
            
            if (inventory == null || inventory.getAvailable() < item.getQuantity()) {
                throw new RuntimeException("Insufficient stock for product: " + product.get("name"));
            }
            
            double price = ((Number) product.get("price")).doubleValue();
            OrderItem orderItem = new OrderItem(
                    item.getProductId(),
                    item.getQuantity(),
                    price,
                    (String) product.get("name")
            );
            
            validatedItems.add(orderItem);
            totalAmount += price * item.getQuantity();
        }
        
        // Create order
        Order order = new Order();
        order.setUserId(userId);
        order.setItems(validatedItems);
        order.setTotalAmount(totalAmount);
        order.setShippingAddress(request.getShippingAddress());
        order.setStatus(OrderStatus.PENDING);
        
        Order savedOrder = orderRepository.save(order);
        
        // Reserve inventory
        for (OrderItem item : validatedItems) {
            Map<String, Object> reserveRequest = new HashMap<>();
            reserveRequest.put("productId", item.getProductId());
            reserveRequest.put("quantity", item.getQuantity());
            reserveRequest.put("orderId", savedOrder.getId());
            
            inventoryServiceClient.post()
                    .uri("/inventory/reserve")
                    .bodyValue(reserveRequest)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
        }
        
        // Create payment
        Map<String, Object> paymentRequest = new HashMap<>();
        paymentRequest.put("orderId", savedOrder.getId());
        paymentRequest.put("amount", totalAmount);
        paymentRequest.put("userId", userId);
        
        Map<String, Object> paymentData = paymentServiceClient.post()
                .uri("/payments/")
                .bodyValue(paymentRequest)
                .retrieve()
                .bodyToMono(Map.class)
                .block();
        
        if (paymentData != null && paymentData.containsKey("payment")) {
            Map<String, Object> payment = (Map<String, Object>) paymentData.get("payment");
            savedOrder.setPaymentId((String) payment.get("id"));
            savedOrder = orderRepository.save(savedOrder);
        }
        
        // Publish order created event
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("orderId", savedOrder.getId());
            event.put("userId", userId);
            event.put("totalAmount", totalAmount);
            event.put("items", validatedItems);
            rabbitTemplate.convertAndSend("order.created", event);
            log.info("Published order.created event for order: {}", savedOrder.getId());
        } catch (Exception e) {
            log.error("Failed to publish order.created event", e);
        }
        
        return savedOrder;
    }
    
    public List<Order> getUserOrders(String userId) {
        return orderRepository.findByUserId(userId);
    }
    
    public Order getOrderById(String id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }
    
    public Order updateOrderStatus(String id, OrderStatus status) {
        Order order = getOrderById(id);
        order.setStatus(status);
        order.setUpdatedAt(LocalDateTime.now());
        Order updatedOrder = orderRepository.save(order);
        
        // Publish status updated event
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("orderId", updatedOrder.getId());
            event.put("userId", updatedOrder.getUserId());
            event.put("status", status.name());
            rabbitTemplate.convertAndSend("order.status.updated", event);
            log.info("Published order.status.updated event for order: {}", updatedOrder.getId());
        } catch (Exception e) {
            log.error("Failed to publish order.status.updated event", e);
        }
        
        return updatedOrder;
    }
}
