package com.ecommerce.orderservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {
    
    @Value("${user.service.url}")
    private String userServiceUrl;
    
    @Value("${product.service.url}")
    private String productServiceUrl;
    
    @Value("${inventory.service.url}")
    private String inventoryServiceUrl;
    
    @Value("${payment.service.url}")
    private String paymentServiceUrl;
    
    @Bean
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }
    
    @Bean
    public WebClient userServiceClient() {
        return webClientBuilder().baseUrl(userServiceUrl).build();
    }
    
    @Bean
    public WebClient productServiceClient() {
        return webClientBuilder().baseUrl(productServiceUrl).build();
    }
    
    @Bean
    public WebClient inventoryServiceClient() {
        return webClientBuilder().baseUrl(inventoryServiceUrl).build();
    }
    
    @Bean
    public WebClient paymentServiceClient() {
        return webClientBuilder().baseUrl(paymentServiceUrl).build();
    }
}
