package com.ecommerce.notificationservice.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Data
@Document(collection = "notifications")
public class Notification {
    @Id
    private String id;
    
    @Indexed
    private String userId;
    
    private NotificationType type;
    private String title;
    private String message;
    private Boolean read = false;
    private Map<String, Object> metadata = new HashMap<>();
    private LocalDateTime createdAt = LocalDateTime.now();
}
