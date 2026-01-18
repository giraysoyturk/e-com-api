package com.ecommerce.inventoryservice.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Document(collection = "inventory")
public class Inventory {
    @Id
    private String id;
    
    @Indexed(unique = true)
    private String productId;
    
    private Integer stock = 0;
    private Integer reserved = 0;
    private Integer available = 0;
    private Integer lowStockThreshold = 10;
    private List<Reservation> reservations = new ArrayList<>();
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    public void calculateAvailable() {
        this.available = this.stock - this.reserved;
    }
}
