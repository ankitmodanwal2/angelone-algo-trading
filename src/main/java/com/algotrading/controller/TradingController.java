package com.algotrading.controller;

import com.algotrading.dto.*;
import com.algotrading.service.AngelOneService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TradingController {

    private final AngelOneService angelOneService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @RequestBody LoginRequest loginRequest) {
        log.info("Login request received for client: {}", loginRequest.getClientId());

        LoginResponse response = angelOneService.login(loginRequest);

        if (response.isSuccess()) {
            return ResponseEntity.ok(ApiResponse.success(response));
        } else {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(response.getMessage()));
        }
    }

    @GetMapping("/positions")
    public ResponseEntity<ApiResponse<List<Position>>> getPositions() {
        log.info("Fetching positions");

        List<Position> positions = angelOneService.getPositions();
        return ResponseEntity.ok(ApiResponse.success(positions));
    }

    @GetMapping("/orders")
    public ResponseEntity<ApiResponse<List<Order>>> getOrders() {
        log.info("Fetching orders");

        List<Order> orders = angelOneService.getOrders();
        return ResponseEntity.ok(ApiResponse.success(orders));
    }

    @PostMapping("/orders")
    public ResponseEntity<ApiResponse<OrderResponse>> placeOrder(
            @RequestBody OrderRequest orderRequest) {
        log.info("Placing order: {}", orderRequest);

        OrderResponse response = angelOneService.placeOrder(orderRequest);

        if (response.isSuccess()) {
            return ResponseEntity.ok(ApiResponse.success(response));
        } else {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(response.getMessage()));
        }
    }

    @DeleteMapping("/orders/{orderId}")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(
            @PathVariable String orderId,
            @RequestParam(required = false, defaultValue = "NORMAL") String variety) {
        log.info("Cancelling order: {}", orderId);

        OrderResponse response = angelOneService.cancelOrder(orderId, variety);

        if (response.isSuccess()) {
            return ResponseEntity.ok(ApiResponse.success(response));
        } else {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(response.getMessage()));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> health() {
        return ResponseEntity.ok(ApiResponse.success("Service is running"));
    }
}
