package com.ecommerce.paymentservice.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Document(collection = "payments")
public class Payment {
    @Id
    private String id;
    private String orderId;
    private String userId;
    private Double amount;
    private String currency = "USD";
    private PaymentStatus status = PaymentStatus.PENDING;
    private PaymentMethod paymentMethod = PaymentMethod.CREDIT_CARD;
    private String transactionId;
    private Map<String, Object> paymentDetails;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();
}
