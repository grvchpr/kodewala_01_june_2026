
package com.ecommerce.entity;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Orders {

    private int orderId;
    private int customerId;
    private BigDecimal totalAmount;
    private String orderStatus;
    private Timestamp orderDate;

    public Orders() {
    }

    // Constructor for creating a new order.
    // MySQL generates orderId and orderDate.
    public Orders(int customerId, BigDecimal totalAmount,
                  String orderStatus) {
        this.customerId = customerId;
        this.totalAmount = totalAmount;
        this.orderStatus = orderStatus;
    }

    // Constructor for orders retrieved from MySQL.
    public Orders(int orderId, int customerId,
                  BigDecimal totalAmount, String orderStatus,
                  Timestamp orderDate) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.totalAmount = totalAmount;
        this.orderStatus = orderStatus;
        this.orderDate = orderDate;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    public Timestamp getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(Timestamp orderDate) {
        this.orderDate = orderDate;
    }

    @Override
    public String toString() {
        return "\n----------------------------------------"
                + "\nOrder ID     : " + orderId
                + "\nCustomer ID  : " + customerId
                + "\nTotal Amount : ₹" + totalAmount
                + "\nStatus       : " + orderStatus
                + "\nOrder Date   : " + orderDate
                + "\n----------------------------------------";
    }
}
