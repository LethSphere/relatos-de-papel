package com.relatos.orders.controller;

import com.relatos.orders.dto.OrderRequest;
import com.relatos.orders.dto.OrderResponse;
import com.relatos.orders.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {
    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.placeOrder(request));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(service.findById(orderId));
    }

    @GetMapping("/users/{userId}/recent")
    public ResponseEntity<List<OrderResponse>> getRecentOrders(@PathVariable Long userId) {
        return ResponseEntity.ok(service.findRecentByUserId(userId));
    }

    @GetMapping("/users/{userId}")
    public ResponseEntity<List<OrderResponse>> getOrderHistory(@PathVariable Long userId) {
        return ResponseEntity.ok(service.findByUserId(userId));
    }
}
