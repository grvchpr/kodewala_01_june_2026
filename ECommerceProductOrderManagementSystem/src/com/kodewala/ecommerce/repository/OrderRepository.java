package com.kodewala.ecommerce.repository;

import java.util.ArrayList;
import java.util.List;

import com.kodewala.ecommerce.model.Order;

public class OrderRepository {

    private final List<Order> orders = new ArrayList<>();

    // Save order
    public void save(Order order) {
        orders.add(order);
    }

    // Find all orders
    public List<Order> findAll() {
        return new ArrayList<>(orders);
    }

    // Find order by ID
    public Order findById(int orderId) {

        for (Order order : orders) {

            if (order.getOrderId() == orderId) {
                return order;
            }
        }

        return null;
    }
}