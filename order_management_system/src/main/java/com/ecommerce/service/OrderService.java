
package com.ecommerce.service;

import java.sql.SQLException;
import java.util.List;

import com.ecommerce.dao.CustomerDAO;
import com.ecommerce.dao.OrderDAO;
import com.ecommerce.dao.ProductDAO;
import com.ecommerce.entity.Customers;
import com.ecommerce.entity.OrderStatus;
import com.ecommerce.entity.Orders;
import com.ecommerce.entity.Products;
import com.ecommerce.exception.CustomerNotFoundException;
import com.ecommerce.exception.InvalidCustomerException;
import com.ecommerce.exception.OrderNotFoundException;

public class OrderService {

    private final OrderDAO orderDAO = new OrderDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();

    public Orders placeOrder(int customerId) throws SQLException {
        validateCustomerId(customerId);
        ensureCustomerExists(customerId);
        return orderDAO.placeOrder(customerId);
    }

    public Orders getOrderById(int orderId) throws SQLException {
        validateOrderId(orderId);

        Orders order = orderDAO.findById(orderId);

        if (order == null) {
            throw new OrderNotFoundException(
                    "Order not found with ID: " + orderId);
        }

        return order;
    }

    public List<Orders> getOrderHistory(int customerId)
            throws SQLException {
        validateCustomerId(customerId);
        ensureCustomerExists(customerId);
        return orderDAO.findByCustomerId(customerId);
    }

    public List<Orders> getAllOrders() throws SQLException {
        return orderDAO.findAll();
    }


public void updateOrderStatus(int orderId, OrderStatus newStatus)
        throws SQLException {

    validateOrderId(orderId);

    if (newStatus == null) {
        throw new IllegalArgumentException(
                "Order status cannot be null.");
    }

    Orders order = orderDAO.findById(orderId);

    if (order == null) {
        throw new OrderNotFoundException(
                "Order not found with ID: " + orderId);
    }

    OrderStatus currentStatus;

    try {
        currentStatus = OrderStatus.valueOf(order.getOrderStatus());
    } catch (IllegalArgumentException e) {
        throw new IllegalStateException(
                "The order has an unrecognized status: "
                        + order.getOrderStatus(), e);
    }

    if (!isValidTransition(currentStatus, newStatus)) {
        throw new IllegalStateException(
                "Invalid order status transition: "
                        + currentStatus + " -> " + newStatus);
    }

    boolean updated = orderDAO.updateStatus(
            orderId, newStatus.name());

    if (!updated) {
        throw new OrderNotFoundException(
                "Order not found with ID: " + orderId);
    }
}


    private boolean isValidTransition(
            OrderStatus current, OrderStatus next) {

        switch (current) {
            case PLACED:
                return next == OrderStatus.CONFIRMED
                        || next == OrderStatus.CANCELLED;

            case CONFIRMED:
                return next == OrderStatus.SHIPPED
                        || next == OrderStatus.CANCELLED;

            case SHIPPED:
                return next == OrderStatus.OUTFORDELIVERY;

            case OUTFORDELIVERY:
                return next == OrderStatus.DELIVERED;

            case DELIVERED:
            case CANCELLED:
            default:
                return false;
        }
    }

    private void ensureCustomerExists(int customerId)
            throws SQLException {

        Customers customer = customerDAO.findById(customerId);

        if (customer == null) {
            throw new CustomerNotFoundException(
                    "Customer not found with ID: " + customerId);
        }
    }

    private void validateCustomerId(int customerId) {
        if (customerId <= 0) {
            throw new InvalidCustomerException(
                    "Customer ID must be positive.");
        }
    }

    private void validateOrderId(int orderId) {
        if (orderId <= 0) {
            throw new OrderNotFoundException(
                    "Order ID must be positive.");
        }
    }
    

public List<com.ecommerce.entity.CartItems> getOrderItems(int orderId)
        throws SQLException {

    validateOrderId(orderId);

    Orders order = orderDAO.findById(orderId);

    if (order == null) {
        throw new OrderNotFoundException(
                "Order not found with ID: " + orderId);
    }

    return orderDAO.findOrderItems(orderId);
}


public Products getProductForOrderItem(int productId)
        throws SQLException {

    Products product = new ProductDAO().findById(productId);

    if (product == null) {
        throw new com.ecommerce.exception.ProductNotFoundException(
                "Product not found with ID: " + productId);
    }

    return product;
}

}
