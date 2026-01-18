package com.ecommerce.notificationservice.config;

import com.ecommerce.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class RabbitMQConfig {
    
    public static final String USER_CREATED_QUEUE = "user.created";
    public static final String ORDER_CREATED_QUEUE = "order.created";
    public static final String ORDER_STATUS_UPDATED_QUEUE = "order.status.updated";
    public static final String PAYMENT_PROCESSED_QUEUE = "payment.processed";
    public static final String PAYMENT_FAILED_QUEUE = "payment.failed";
    public static final String INVENTORY_LOW_STOCK_QUEUE = "inventory.low_stock";
    
    private final NotificationService notificationService;
    
    @Bean
    public Queue userCreatedQueue() {
        return new Queue(USER_CREATED_QUEUE, true);
    }
    
    @Bean
    public Queue orderCreatedQueue() {
        return new Queue(ORDER_CREATED_QUEUE, true);
    }
    
    @Bean
    public Queue orderStatusUpdatedQueue() {
        return new Queue(ORDER_STATUS_UPDATED_QUEUE, true);
    }
    
    @Bean
    public Queue paymentProcessedQueue() {
        return new Queue(PAYMENT_PROCESSED_QUEUE, true);
    }
    
    @Bean
    public Queue paymentFailedQueue() {
        return new Queue(PAYMENT_FAILED_QUEUE, true);
    }
    
    @Bean
    public Queue inventoryLowStockQueue() {
        return new Queue(INVENTORY_LOW_STOCK_QUEUE, true);
    }
    
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
    
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }
    
    @RabbitListener(queues = USER_CREATED_QUEUE)
    public void handleUserCreated(Map<String, Object> userData) {
        try {
            String userId = (String) userData.get("userId");
            String email = (String) userData.get("email");
            notificationService.createNotification(
                    userId,
                    "USER_CREATED",
                    "Welcome!",
                    "Welcome to our platform, " + email + "!",
                    userData
            );
        } catch (Exception e) {
            log.error("Error handling user.created event", e);
        }
    }
    
    @RabbitListener(queues = ORDER_CREATED_QUEUE)
    public void handleOrderCreated(Map<String, Object> orderData) {
        try {
            String userId = (String) orderData.get("userId");
            String orderId = (String) orderData.get("orderId");
            notificationService.createNotification(
                    userId,
                    "ORDER_CREATED",
                    "Order Created",
                    "Your order " + orderId + " has been created successfully.",
                    orderData
            );
        } catch (Exception e) {
            log.error("Error handling order.created event", e);
        }
    }
    
    @RabbitListener(queues = ORDER_STATUS_UPDATED_QUEUE)
    public void handleOrderStatusUpdated(Map<String, Object> orderData) {
        try {
            String userId = (String) orderData.get("userId");
            String orderId = (String) orderData.get("orderId");
            String status = (String) orderData.get("status");
            notificationService.createNotification(
                    userId,
                    "ORDER_STATUS",
                    "Order Status Update",
                    "Your order " + orderId + " is now " + status + ".",
                    orderData
            );
        } catch (Exception e) {
            log.error("Error handling order.status.updated event", e);
        }
    }
    
    @RabbitListener(queues = PAYMENT_PROCESSED_QUEUE)
    public void handlePaymentProcessed(Map<String, Object> paymentData) {
        try {
            String orderId = (String) paymentData.get("orderId");
            Object userIdObj = paymentData.get("userId");
            if (userIdObj != null) {
                String userId = userIdObj.toString();
                notificationService.createNotification(
                        userId,
                        "PAYMENT_PROCESSED",
                        "Payment Successful",
                        "Payment for order " + orderId + " has been processed successfully.",
                        paymentData
                );
            }
        } catch (Exception e) {
            log.error("Error handling payment.processed event", e);
        }
    }
    
    @RabbitListener(queues = PAYMENT_FAILED_QUEUE)
    public void handlePaymentFailed(Map<String, Object> paymentData) {
        try {
            String orderId = (String) paymentData.get("orderId");
            Object userIdObj = paymentData.get("userId");
            if (userIdObj != null) {
                String userId = userIdObj.toString();
                notificationService.createNotification(
                        userId,
                        "PAYMENT_FAILED",
                        "Payment Failed",
                        "Payment for order " + orderId + " has failed. Please try again.",
                        paymentData
                );
            }
        } catch (Exception e) {
            log.error("Error handling payment.failed event", e);
        }
    }
    
    @RabbitListener(queues = INVENTORY_LOW_STOCK_QUEUE)
    public void handleLowStock(Map<String, Object> inventoryData) {
        try {
            String productId = (String) inventoryData.get("productId");
            Object availableObj = inventoryData.get("available");
            notificationService.createNotification(
                    "admin",
                    "LOW_STOCK",
                    "Low Stock Alert",
                    "Product " + productId + " is running low on stock: " + availableObj + " units remaining.",
                    inventoryData
            );
        } catch (Exception e) {
            log.error("Error handling inventory.low_stock event", e);
        }
    }
}
