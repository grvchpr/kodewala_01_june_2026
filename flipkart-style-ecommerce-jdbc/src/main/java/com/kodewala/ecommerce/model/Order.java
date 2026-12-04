package com.kodewala.ecommerce.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Order {
    private final long orderId, customerId;
    private final BigDecimal totalAmount;
    private final OrderStatus orderStatus;
    private final LocalDateTime createdAt;

    public Order(long orderId, long customerId, BigDecimal totalAmount, OrderStatus orderStatus, LocalDateTime createdAt) {
        this.orderId = orderId; this.customerId = customerId; this.totalAmount = totalAmount;
        this.orderStatus = orderStatus; this.createdAt = createdAt;
    }
    public long getOrderId() { return orderId; }
    public long getCustomerId() { return customerId; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public OrderStatus getOrderStatus() { return orderStatus; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    @Override public String toString() {
        return "Order{id=" + orderId + ", customerId=" + customerId + ", total=₹" + totalAmount
            + ", status=" + orderStatus + ", createdAt=" + createdAt + "}";
    }
}
