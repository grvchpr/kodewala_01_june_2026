package com.kodewala.ecommerce.model;

import java.math.BigDecimal;

public class CartItem {
    private final long cartId, customerId, productId;
    private final String productName;
    private final int quantity;
    private final BigDecimal unitPrice;

    public CartItem(long cartId, long customerId, long productId, String productName, int quantity, BigDecimal unitPrice) {
        this.cartId = cartId; this.customerId = customerId; this.productId = productId;
        this.productName = productName; this.quantity = quantity; this.unitPrice = unitPrice;
    }
    public long getCartId() { return cartId; }
    public long getCustomerId() { return customerId; }
    public long getProductId() { return productId; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public BigDecimal getLineTotal() { return unitPrice.multiply(BigDecimal.valueOf(quantity)); }

    @Override public String toString() {
        return productName + " x " + quantity + " @ ₹" + unitPrice + " = ₹" + getLineTotal();
    }
}
