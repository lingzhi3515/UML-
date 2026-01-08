package com.shop.gateway.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
public class GatewayTestController {

    @GetMapping("/")
    public Mono<String> home() {
        return Mono.just("Shop API Gateway is running. APIs: /api/user/**, /api/product/**, /api/cart/**");
    }

    @GetMapping("/gateway/health")
    public Mono<String> health() {
        return Mono.just("{\"service\":\"api-gateway\",\"status\":\"UP\"}");
    }
}