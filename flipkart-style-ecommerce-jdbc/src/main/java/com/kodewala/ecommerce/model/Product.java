package com.kodewala.ecommerce.model;

import java.math.BigDecimal;

public class Product {
    private final long productId;
    private final String productName;
    private final String description;
    private final BigDecimal price;
    private final int stockQuantity;

    public Product(long productId, String productName, String description, BigDecimal price, int stockQuantity) {
        this.productId = productId; this.productName = productName; this.description = description;
        this.price = price; this.stockQuantity = stockQuantity;
    }
    public long getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public int getStockQuantity() { return stockQuantity; }

    @Override public String toString() {
        return "Product{id=" + productId + ", name='" + productName + "', price=₹" + price + ", stock=" + stockQuantity + "}";
    }
}
