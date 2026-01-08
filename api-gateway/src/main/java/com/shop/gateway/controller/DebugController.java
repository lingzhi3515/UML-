package com.shop.gateway.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/debug")
public class DebugController {

    private final WebClient webClient;

    public DebugController(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
    }

    /**
     * 测试直接连接user-service
     */
    @GetMapping("/direct/user")
    public Mono<ResponseEntity<Map<String, Object>>> testDirectUser() {
        log.info("测试直接连接user-service...");

        return webClient.get()
                .uri("http://localhost:8081/api/user/health")
                .retrieve()
                .toEntity(String.class)
                .timeout(Duration.ofSeconds(5))
                .map(response -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("directAccess", "SUCCESS");
                    result.put("statusCode", response.getStatusCodeValue());
                    result.put("responseBody", response.getBody());
                    result.put("headers", response.getHeaders());
                    return ResponseEntity.ok(result);
                })
                .onErrorResume(error -> {
                    log.error("直接连接user-service失败: {}", error.getMessage());
                    Map<String, Object> result = new HashMap<>();
                    result.put("directAccess", "FAILED");
                    result.put("error", error.getMessage());
                    return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result));
                });
    }

    /**
     * 测试网关路由到user-service
     */
    @GetMapping("/gateway/user")
    public Mono<ResponseEntity<Map<String, Object>>> testGatewayUser() {
        log.info("测试网关路由到user-service...");

        return webClient.get()
                .uri("http://localhost:8080/api/user/health")
                .retrieve()
                .toEntity(String.class)
                .timeout(Duration.ofSeconds(5))
                .map(response -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("gatewayAccess", "SUCCESS");
                    result.put("statusCode", response.getStatusCodeValue());
                    result.put("responseBody", response.getBody());
                    return ResponseEntity.ok(result);
                })
                .onErrorResume(error -> {
                    log.error("网关路由失败: {}", error.getMessage());
                    Map<String, Object> result = new HashMap<>();
                    result.put("gatewayAccess", "FAILED");
                    result.put("error", error.getMessage());
                    result.put("errorType", error.getClass().getName());
                    return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result));
                });
    }

    /**
     * 测试所有路由配置
     */
    @GetMapping("/test/all")
    public Mono<ResponseEntity<Map<String, Object>>> testAllRoutes() {
        Map<String, Object> results = new HashMap<>();

        return testRoute("/", "网关根路径")
                .flatMap(result1 -> {
                    results.put("gatewayRoot", result1);
                    return testRoute("/api/user/health", "用户服务健康检查");
                })
                .flatMap(result2 -> {
                    results.put("userService", result2);
                    return testRoute("/api/product/health", "商品服务健康检查");
                })
                .flatMap(result3 -> {
                    results.put("productService", result3);
                    return testRoute("/api/product/list", "商品列表");
                })
                .map(result4 -> {
                    results.put("productList", result4);
                    return ResponseEntity.ok(results);
                });
    }

    private Mono<Map<String, Object>> testRoute(String path, String description) {
        return webClient.get()
                .uri("http://localhost:8080" + path)
                .retrieve()
                .toEntity(String.class)
                .timeout(Duration.ofSeconds(3))
                .map(response -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("path", path);
                    result.put("description", description);
                    result.put("status", "SUCCESS");
                    result.put("statusCode", response.getStatusCodeValue());
                    result.put("body", response.getBody());
                    return result;
                })
                .onErrorResume(error -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("path", path);
                    result.put("description", description);
                    result.put("status", "FAILED");
                    result.put("error", error.getMessage());
                    return Mono.just(result);
                });
    }
}