package com.kodewala.ecommerce.model;

import java.math.BigDecimal;

public class OrderItem {
    private final long orderItemId, orderId, productId;
    private final int quantity;
    private final BigDecimal unitPrice;

    public OrderItem(long orderItemId, long orderId, long productId, int quantity, BigDecimal unitPrice) {
        this.orderItemId = orderItemId; this.orderId = orderId; this.productId = productId;
        this.quantity = quantity; this.unitPrice = unitPrice;
    }
    public long getOrderItemId() { return orderItemId; }
    public long getOrderId() { return orderId; }
    public long getProductId() { return productId; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public BigDecimal getLineTotal() { return unitPrice.multiply(BigDecimal.valueOf(quantity)); }

    @Override public String toString() {
        return "OrderItem{productId=" + productId + ", quantity=" + quantity
            + ", unitPrice=₹" + unitPrice + ", total=₹" + getLineTotal() + "}";
    }
}
