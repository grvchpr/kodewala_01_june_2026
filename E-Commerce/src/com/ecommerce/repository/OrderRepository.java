package com.ecommerce.repository;

import java.util.ArrayList;
import java.util.List;

import com.ecommerce.model.Order;

//Repository
public class OrderRepository {

	private final List<Order> orders = new ArrayList<>();

	// Add order
	public void addOrder(Order order) {
		orders.add(order);
	}

	// Get all orders
	public List<Order> getAllOrders() {
		return new ArrayList<>(orders);
	}

	// Get order by ID
	public Order getOrderById(int orderId) {
		for (Order order : orders) {
			if (order.getOrderId() == orderId) {
				return order;
			}
		}
		return null;
	}
}
