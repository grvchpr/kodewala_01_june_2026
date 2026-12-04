
package com.ecommerce.entity;

import java.math.BigDecimal;

public class Products {

    private int productId;
    private String productName;
    private String category;
    private BigDecimal price;
    private int quantity;
    private String brand;

    public Products() {
    }

    // creating a new product.
    // productId automatically auto increment.
    public Products(String productName, String category,
                    BigDecimal price, int quantity,
                    String brand) {
        this.productName = productName;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
        this.brand = brand;
    }

    // products retrieved.
    public Products(int productId, String productName,
                    String category, BigDecimal price,
                    int quantity, String brand) {
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
        this.brand = brand;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    @Override
    public String toString() {
        return "\n----------------------------------------"
                + "\nProduct ID   : " + productId
                + "\nProduct Name : " + productName
                + "\nCategory     : " + category
                + "\nBrand        : " + brand
                + "\nPrice        : ₹" + price
                + "\nStock        : " + quantity
                + "\n----------------------------------------";
    }
}
