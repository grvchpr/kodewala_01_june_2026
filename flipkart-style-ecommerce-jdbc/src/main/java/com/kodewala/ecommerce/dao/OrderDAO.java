package com.kodewala.ecommerce.dao;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import com.kodewala.ecommerce.config.DBConnection;
import com.kodewala.ecommerce.exception.*;
import com.kodewala.ecommerce.model.*;

public class OrderDAO {
    public Order placeOrder(long customerId) throws IOException {
        if (customerId <= 0) throw new IllegalArgumentException("Customer ID must be positive.");
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement p = c.prepareStatement("SELECT customer_id FROM customers WHERE customer_id = ?")) {
                    p.setLong(1, customerId);
                    try (ResultSet r = p.executeQuery()) {
                        if (!r.next()) throw new CustomerNotFoundException("Customer not found: " + customerId);
                    }
                }
                List<Line> lines = new ArrayList<>();
                try (PreparedStatement p = c.prepareStatement("SELECT product_id, quantity FROM cart WHERE customer_id = ? ORDER BY product_id FOR UPDATE")) {
                    p.setLong(1, customerId);
                    try (ResultSet r = p.executeQuery()) { while (r.next()) lines.add(new Line(r.getLong(1), r.getInt(2))); }
                }
                if (lines.isEmpty()) throw new EmptyCartException("Cart is empty.");
                lines.sort(Comparator.comparingLong(a -> a.productId));

                List<BigDecimal> prices = new ArrayList<>();
                BigDecimal total = BigDecimal.ZERO;
                for (Line line : lines) {
                    if (line.quantity <= 0) throw new InvalidCartException("Invalid quantity for product " + line.productId);
                    try (PreparedStatement p = c.prepareStatement("SELECT price, stock_quantity FROM products WHERE product_id = ? FOR UPDATE")) {
                        p.setLong(1, line.productId);
                        try (ResultSet r = p.executeQuery()) {
                            if (!r.next()) throw new ProductNotFoundException("Product not found: " + line.productId);
                            BigDecimal price = r.getBigDecimal("price");
                            int stock = r.getInt("stock_quantity");
                            if (price == null || price.signum() < 0 || stock < 0) throw new InvalidCartException("Invalid price/stock for product " + line.productId);
                            if (line.quantity > stock) throw new InsufficientStockException("Insufficient stock for product " + line.productId + ": requested " + line.quantity + ", available " + stock);
                            prices.add(price);
                            total = total.add(price.multiply(BigDecimal.valueOf(line.quantity)));
                        }
                    }
                }
                long orderId;
                try (PreparedStatement p = c.prepareStatement("INSERT INTO orders(customer_id, total_amount, order_status) VALUES(?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                    p.setLong(1, customerId); p.setBigDecimal(2, total); p.setString(3, OrderStatus.PLACED.name());
                    if (p.executeUpdate() != 1) throw new SQLException("Order header insert failed.");
                    try (ResultSet keys = p.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("Generated order ID was not returned.");
                        orderId = keys.getLong(1);
                    }
                }
                try (PreparedStatement p = c.prepareStatement("INSERT INTO order_items(order_id, product_id, quantity, unit_price) VALUES(?, ?, ?, ?)")) {
                    for (int i = 0; i < lines.size(); i++) {
                        Line line = lines.get(i);
                        p.setLong(1, orderId); p.setLong(2, line.productId); p.setInt(3, line.quantity); p.setBigDecimal(4, prices.get(i)); p.addBatch();
                    }
                    int[] results = p.executeBatch();
                    if (results.length != lines.size()) throw new SQLException("Order item batch incomplete.");
                    for (int result : results) if (result == Statement.EXECUTE_FAILED) throw new SQLException("Order item batch failed.");
                }
                for (Line line : lines) {
                    try (PreparedStatement p = c.prepareStatement("UPDATE products SET stock_quantity = stock_quantity - ? WHERE product_id = ? AND stock_quantity >= ?")) {
                        p.setInt(1, line.quantity); p.setLong(2, line.productId); p.setInt(3, line.quantity);
                        if (p.executeUpdate() != 1) throw new InsufficientStockException("Stock changed for product " + line.productId);
                    }
                }
                try (PreparedStatement p = c.prepareStatement("DELETE FROM cart WHERE customer_id = ?")) { p.setLong(1, customerId); p.executeUpdate(); }
                LocalDateTime createdAt;
                try (PreparedStatement p = c.prepareStatement("SELECT created_at FROM orders WHERE order_id = ?")) {
                    p.setLong(1, orderId);
                    try (ResultSet r = p.executeQuery()) {
                        if (!r.next()) throw new SQLException("Order timestamp not found.");
                        Timestamp ts = r.getTimestamp(1); createdAt = ts == null ? null : ts.toLocalDateTime();
                    }
                }
                Order order = new Order(orderId, customerId, total, OrderStatus.PLACED, createdAt);
                c.commit();
                return order;
            } catch (SQLException | RuntimeException ex) {
                try { c.rollback(); } catch (SQLException rollback) { ex.addSuppressed(rollback); }
                if (ex instanceof SQLException) throw new OrderPersistenceException("Database error during checkout; rollback attempted.", ex);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new OrderPersistenceException("Database connection/transaction failed; verify connection and transaction outcome.", ex);
        }
    }

    public List<Order> findOrderHistory(long customerId) throws IOException {
        if (customerId <= 0) throw new IllegalArgumentException("Customer ID must be positive.");
        List<Order> out = new ArrayList<>();
        String sql = "SELECT order_id, customer_id, total_amount, order_status, created_at FROM orders WHERE customer_id = ? ORDER BY created_at DESC, order_id DESC";
        try (Connection c = DBConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, customerId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    Timestamp ts = r.getTimestamp("created_at");
                    out.add(new Order(r.getLong("order_id"), r.getLong("customer_id"), r.getBigDecimal("total_amount"),
                        OrderStatus.valueOf(r.getString("order_status")), ts == null ? null : ts.toLocalDateTime()));
                }
            }
        } catch (SQLException ex) { throw new OrderPersistenceException("Could not retrieve order history.", ex); }
        return out;
    }

    public List<OrderItem> findOrderItems(long orderId) throws IOException {
        if (orderId <= 0) throw new IllegalArgumentException("Order ID must be positive.");
        List<OrderItem> out = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement p = c.prepareStatement("SELECT order_item_id, order_id, product_id, quantity, unit_price FROM order_items WHERE order_id = ? ORDER BY order_item_id")) {
            p.setLong(1, orderId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) out.add(new OrderItem(r.getLong(1), r.getLong(2), r.getLong(3), r.getInt(4), r.getBigDecimal(5)));
            }
        } catch (SQLException ex) { throw new OrderPersistenceException("Could not retrieve order items.", ex); }
        return out;
    }

    private static final class Line {
        private final long productId; private final int quantity;
        private Line(long productId, int quantity) { this.productId = productId; this.quantity = quantity; }
    }
}
