package com.ecommerce.paymentservice.service;

import com.ecommerce.paymentservice.dto.CreatePaymentRequest;
import com.ecommerce.paymentservice.model.Payment;
import com.ecommerce.paymentservice.model.PaymentStatus;
import com.ecommerce.paymentservice.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {
    
    private final PaymentRepository paymentRepository;
    private final RabbitTemplate rabbitTemplate;
    
    public Payment createPayment(CreatePaymentRequest request) {
        Payment payment = new Payment();
        payment.setOrderId(request.getOrderId());
        payment.setUserId(request.getUserId());
        payment.setAmount(request.getAmount());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setPaymentDetails(request.getPaymentDetails());
        
        Payment savedPayment = paymentRepository.save(payment);
        
        // Process payment asynchronously
        processPaymentAsync(savedPayment);
        
        return savedPayment;
    }
    
    @Async
    public void processPaymentAsync(Payment payment) {
        try {
            // Simulate payment processing delay
            Thread.sleep(1000);
            
            // Simulate 95% success rate
            boolean success = Math.random() > 0.05;
            
            if (success) {
                payment.setStatus(PaymentStatus.PROCESSING);
                payment.setTransactionId("TXN-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8));
                payment.setUpdatedAt(LocalDateTime.now());
                paymentRepository.save(payment);
                
                // Publish success event
                Map<String, Object> event = new HashMap<>();
                event.put("paymentId", payment.getId());
                event.put("orderId", payment.getOrderId());
                event.put("userId", payment.getUserId());
                event.put("amount", payment.getAmount());
                event.put("status", payment.getStatus().name());
                event.put("transactionId", payment.getTransactionId());
                rabbitTemplate.convertAndSend("payment.processed", event);
                log.info("Payment processed successfully: {}", payment.getId());
            } else {
                payment.setStatus(PaymentStatus.FAILED);
                payment.setUpdatedAt(LocalDateTime.now());
                paymentRepository.save(payment);
                
                // Publish failure event
                Map<String, Object> event = new HashMap<>();
                event.put("paymentId", payment.getId());
                event.put("orderId", payment.getOrderId());
                event.put("userId", payment.getUserId());
                event.put("amount", payment.getAmount());
                event.put("status", payment.getStatus().name());
                rabbitTemplate.convertAndSend("payment.failed", event);
                log.warn("Payment failed: {}", payment.getId());
            }
        } catch (Exception e) {
            log.error("Error processing payment", e);
            payment.setStatus(PaymentStatus.FAILED);
            payment.setUpdatedAt(LocalDateTime.now());
            paymentRepository.save(payment);
        }
    }
    
    public Payment getPaymentById(String id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
    }
    
    public List<Payment> getPaymentsByUserId(String userId) {
        return paymentRepository.findByUserId(userId);
    }
    
    public Payment updatePaymentStatus(String id, PaymentStatus status) {
        Payment payment = getPaymentById(id);
        payment.setStatus(status);
        payment.setUpdatedAt(LocalDateTime.now());
        return paymentRepository.save(payment);
    }
}
