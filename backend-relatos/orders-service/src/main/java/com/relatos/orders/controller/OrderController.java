package com.relatos.orders.controller;

import com.relatos.orders.dto.OrderRequest;
import com.relatos.orders.dto.OrderResponse;
import com.relatos.orders.security.AuthenticatedUser;
import com.relatos.orders.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody OrderRequest request,
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.placeOrder(request, user));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrder(
            @PathVariable Long orderId,
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        return ResponseEntity.ok(service.findById(orderId, user));
    }

    @GetMapping("/me/recent")
    public ResponseEntity<List<OrderResponse>> getMyRecentOrders(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(service.findRecentByUser(user));
    }

    @GetMapping("/me")
    public ResponseEntity<List<OrderResponse>> getMyOrderHistory(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(service.findByUser(user));
    }

    @GetMapping("/users/{userId}/recent")
    public ResponseEntity<List<OrderResponse>> getRecentOrders(
            @PathVariable Long userId,
            @AuthenticationPrincipal AuthenticatedUser currentUser
    ) {
        return ResponseEntity.ok(service.findRecentByUserId(userId, currentUser));
    }

    @GetMapping("/users/{userId}")
    public ResponseEntity<List<OrderResponse>> getOrderHistory(
            @PathVariable Long userId,
            @AuthenticationPrincipal AuthenticatedUser currentUser
    ) {
        return ResponseEntity.ok(service.findByUserId(userId, currentUser));
    }
}
