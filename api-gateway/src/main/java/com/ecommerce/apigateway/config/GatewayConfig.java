package com.ecommerce.apigateway.config;

import com.ecommerce.apigateway.filter.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Value("${services.user.url:http://localhost:3001}")
    private String userServiceUrl;

    @Value("${services.product.url:http://localhost:3002}")
    private String productServiceUrl;

    @Value("${services.order.url:http://localhost:3003}")
    private String orderServiceUrl;

    @Value("${services.payment.url:http://localhost:3004}")
    private String paymentServiceUrl;

    @Value("${services.inventory.url:http://localhost:3005}")
    private String inventoryServiceUrl;

    @Value("${services.notification.url:http://localhost:3006}")
    private String notificationServiceUrl;

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // User Service - Strip /api prefix, route to /users/**
                .route("user-service", r -> r
                        .path("/api/users/**")
                        .filters(f -> f
                                .stripPrefix(1)  // Remove /api, keep /users/**
                                .filter(jwtAuthenticationFilter.apply(new JwtAuthenticationFilter.Config())))
                        .uri(userServiceUrl))
                
                // Product Service - Strip /api prefix, route to /products/**
                .route("product-service", r -> r
                        .path("/api/products/**")
                        .filters(f -> f
                                .stripPrefix(1)  // Remove /api, keep /products/**
                                .filter(jwtAuthenticationFilter.apply(new JwtAuthenticationFilter.Config())))
                        .uri(productServiceUrl))
                
                // Order Service - Strip /api prefix, route to /orders/**
                .route("order-service", r -> r
                        .path("/api/orders/**")
                        .filters(f -> f
                                .stripPrefix(1)  // Remove /api, keep /orders/**
                                .filter(jwtAuthenticationFilter.apply(new JwtAuthenticationFilter.Config())))
                        .uri(orderServiceUrl))
                
                // Payment Service - Strip /api prefix, route to /payments/**
                .route("payment-service", r -> r
                        .path("/api/payments/**")
                        .filters(f -> f
                                .stripPrefix(1)  // Remove /api, keep /payments/**
                                .filter(jwtAuthenticationFilter.apply(new JwtAuthenticationFilter.Config())))
                        .uri(paymentServiceUrl))
                
                // Inventory Service - Strip /api prefix, route to /inventory/**
                .route("inventory-service", r -> r
                        .path("/api/inventory/**")
                        .filters(f -> f
                                .stripPrefix(1)  // Remove /api, keep /inventory/**
                                .filter(jwtAuthenticationFilter.apply(new JwtAuthenticationFilter.Config())))
                        .uri(inventoryServiceUrl))
                
                // Notification Service - Strip /api prefix, route to /notifications/**
                .route("notification-service", r -> r
                        .path("/api/notifications/**")
                        .filters(f -> f
                                .stripPrefix(1)  // Remove /api, keep /notifications/**
                                .filter(jwtAuthenticationFilter.apply(new JwtAuthenticationFilter.Config())))
                        .uri(notificationServiceUrl))
                
                .build();
    }
}
