package com.ecommerce.productservice.service;

import com.ecommerce.productservice.dto.*;
import com.ecommerce.productservice.model.Product;
import com.ecommerce.productservice.repository.ProductRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {
    
    private final ProductRepository productRepository;
    private final RabbitTemplate rabbitTemplate;
    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;
    
    public ProductListResponse getAllProducts(String category, String search, int page, int limit) {
        String cacheKey = String.format("products:%s:%s:%d:%d", 
            category != null ? category : "all", 
            search != null ? search : "none", 
            page, limit);
        
        // Try to get from cache
        try {
            String cached = redisTemplate.opsForValue().get(cacheKey);
            if (cached != null) {
                return objectMapper.readValue(cached, ProductListResponse.class);
            }
        } catch (Exception e) {
            log.warn("Failed to get products from cache", e);
        }
        
        Pageable pageable = PageRequest.of(page - 1, limit, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Product> productPage;
        
        if (category != null && search != null) {
            productPage = productRepository.findByCategoryAndSearch(category, search, pageable);
        } else if (category != null) {
            productPage = productRepository.findByCategory(category, pageable);
        } else if (search != null) {
            productPage = productRepository.searchProducts(search, pageable);
        } else {
            productPage = productRepository.findAll(pageable);
        }
        
        PaginationInfo pagination = new PaginationInfo(
            page,
            limit,
            productPage.getTotalElements(),
            productPage.getTotalPages()
        );
        
        ProductListResponse response = new ProductListResponse(productPage.getContent(), pagination);
        
        // Cache for 5 minutes
        try {
            String responseJson = objectMapper.writeValueAsString(response);
            redisTemplate.opsForValue().set(cacheKey, responseJson, 5, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.warn("Failed to cache products", e);
        }
        
        return response;
    }
    
    public Product getProductById(String id) {
        String cacheKey = "product:" + id;
        
        // Try to get from cache
        try {
            String cached = redisTemplate.opsForValue().get(cacheKey);
            if (cached != null) {
                return objectMapper.readValue(cached, Product.class);
            }
        } catch (Exception e) {
            log.warn("Failed to get product from cache", e);
        }
        
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        
        // Cache for 5 minutes
        try {
            String productJson = objectMapper.writeValueAsString(product);
            redisTemplate.opsForValue().set(cacheKey, productJson, 5, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.warn("Failed to cache product", e);
        }
        
        return product;
    }
    
    public Product createProduct(ProductRequest request) {
        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setCategory(request.getCategory());
        product.setStock(request.getStock());
        product.setImageUrl(request.getImageUrl());
        
        Product savedProduct = productRepository.save(product);
        
        // Publish product created event
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("productId", savedProduct.getId());
            event.put("name", savedProduct.getName());
            event.put("price", savedProduct.getPrice());
            event.put("stock", savedProduct.getStock());
            rabbitTemplate.convertAndSend("product.created", event);
            log.info("Published product.created event for product: {}", savedProduct.getId());
        } catch (Exception e) {
            log.error("Failed to publish product.created event", e);
        }
        
        // Invalidate cache
        invalidateProductsCache();
        
        return savedProduct;
    }
    
    public Product updateProduct(String id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setCategory(request.getCategory());
        product.setStock(request.getStock());
        product.setImageUrl(request.getImageUrl());
        product.setUpdatedAt(LocalDateTime.now());
        
        Product updatedProduct = productRepository.save(product);
        
        // Publish product updated event
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("productId", updatedProduct.getId());
            event.put("name", updatedProduct.getName());
            event.put("price", updatedProduct.getPrice());
            event.put("stock", updatedProduct.getStock());
            rabbitTemplate.convertAndSend("product.updated", event);
            log.info("Published product.updated event for product: {}", updatedProduct.getId());
        } catch (Exception e) {
            log.error("Failed to publish product.updated event", e);
        }
        
        // Invalidate cache
        invalidateProductsCache();
        redisTemplate.delete("product:" + id);
        
        return updatedProduct;
    }
    
    public void deleteProduct(String id) {
        productRepository.deleteById(id);
        invalidateProductsCache();
        redisTemplate.delete("product:" + id);
    }
    
    private void invalidateProductsCache() {
        try {
            redisTemplate.keys("products:*").forEach(key -> redisTemplate.delete(key));
        } catch (Exception e) {
            log.warn("Failed to invalidate products cache", e);
        }
    }
}
