package com.relatos.orders.event;

import com.relatos.orders.entity.BookOrder;
import com.relatos.orders.entity.OrderItem;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderCreatedEvent {
    private Long orderId;
    private Long userId;
    private String userEmail;
    private LocalDateTime createdAt;
    private BigDecimal total;
    private List<OrderCreatedItemEvent> items;

    public static OrderCreatedEvent from(BookOrder order) {
        OrderCreatedEvent event = new OrderCreatedEvent();
        event.setOrderId(order.getId());
        event.setUserId(order.getUserId());
        event.setUserEmail(order.getUserEmail());
        event.setCreatedAt(order.getCreatedAt());
        event.setTotal(order.getTotalAmount());
        event.setItems(order.getItems().stream().map(OrderCreatedEvent::toItemEvent).toList());
        return event;
    }

    private static OrderCreatedItemEvent toItemEvent(OrderItem item) {
        OrderCreatedItemEvent event = new OrderCreatedItemEvent();
        event.setBookId(item.getBookId());
        event.setTitle(item.getTitle());
        event.setQuantity(item.getQuantity());
        return event;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public List<OrderCreatedItemEvent> getItems() {
        return items;
    }

    public void setItems(List<OrderCreatedItemEvent> items) {
        this.items = items;
    }
}
