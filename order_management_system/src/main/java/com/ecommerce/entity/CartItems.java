
package com.ecommerce.entity;

import java.math.BigDecimal;

public class CartItems {

    private int orderItemId;
    private int orderId;
    private int productId;
    private int quantity;
    private BigDecimal price;
    private BigDecimal subtotal;

    public CartItems() {
    }

    // Constructor for a new order item.
    // MySQL generates orderItemId.
    public CartItems(int orderId, int productId,
                     int quantity, BigDecimal price) {
        this.orderId = orderId;
        this.productId = productId;
        this.quantity = quantity;
        this.price = price;
        this.subtotal = price.multiply(
                BigDecimal.valueOf(quantity));
    }

    public CartItems(int orderItemId, int orderId,
                     int productId, int quantity,
                     BigDecimal price, BigDecimal subtotal) {
        this.orderItemId = orderItemId;
        this.orderId = orderId;
        this.productId = productId;
        this.quantity = quantity;
        this.price = price;
        this.subtotal = subtotal;
    }

    public int getOrderItemId() {
        return orderItemId;
    }

    public void setOrderItemId(int orderItemId) {
        this.orderItemId = orderItemId;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    @Override
    public String toString() {
        return "Order Item ID : " + orderItemId
                + "\nOrder ID      : " + orderId
                + "\nProduct ID    : " + productId
                + "\nQuantity      : " + quantity
                + "\nUnit Price    : ₹" + price
                + "\nSubtotal      : ₹" + subtotal;
    }
}
