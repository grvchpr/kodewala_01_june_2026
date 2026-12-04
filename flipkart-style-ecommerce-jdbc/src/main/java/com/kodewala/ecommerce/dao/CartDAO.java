package com.kodewala.ecommerce.dao;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.kodewala.ecommerce.config.DBConnection;
import com.kodewala.ecommerce.model.CartItem;

public class CartDAO {
    public void addToCart(long customerId, long productId, int quantity) throws SQLException, IOException {
        validateIds(customerId, productId);
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive.");
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                int stock;
                try (PreparedStatement p = c.prepareStatement("SELECT stock_quantity FROM products WHERE product_id = ? FOR UPDATE")) {
                    p.setLong(1, productId);
                    try (ResultSet r = p.executeQuery()) {
                        if (!r.next()) throw new IllegalArgumentException("Product not found: " + productId);
                        stock = r.getInt(1);
                    }
                }
                try (PreparedStatement p = c.prepareStatement("SELECT customer_id FROM customers WHERE customer_id = ?")) {
                    p.setLong(1, customerId);
                    try (ResultSet r = p.executeQuery()) {
                        if (!r.next()) throw new IllegalArgumentException("Customer not found: " + customerId);
                    }
                }
                int existing = 0;
                try (PreparedStatement p = c.prepareStatement("SELECT quantity FROM cart WHERE customer_id = ? AND product_id = ?")) {
                    p.setLong(1, customerId); p.setLong(2, productId);
                    try (ResultSet r = p.executeQuery()) { if (r.next()) existing = r.getInt(1); }
                }
                if (existing < 0 || existing > stock || quantity > stock - existing) {
                    throw new IllegalArgumentException("Insufficient stock. Available to add: " + Math.max(0, stock - existing));
                }
                try (PreparedStatement p = c.prepareStatement("INSERT INTO cart(customer_id, product_id, quantity) VALUES(?, ?, ?) ON DUPLICATE KEY UPDATE quantity = quantity + ?")) {
                    p.setLong(1, customerId); p.setLong(2, productId); p.setInt(3, quantity); p.setInt(4, quantity);
                    p.executeUpdate();
                }
                c.commit();
            } catch (SQLException | RuntimeException ex) {
                try { c.rollback(); } catch (SQLException rollback) { ex.addSuppressed(rollback); }
                throw ex;
            }
        }
    }
    public List<CartItem> findCartItems(long customerId) throws SQLException, IOException {
        if (customerId <= 0) throw new IllegalArgumentException("Customer ID must be positive.");
        List<CartItem> out = new ArrayList<>();
        String sql = "SELECT c.cart_id, c.customer_id, c.product_id, p.product_name, c.quantity, p.price FROM cart c JOIN products p ON p.product_id = c.product_id WHERE c.customer_id = ? ORDER BY c.cart_id";
        try (Connection c = DBConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, customerId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) out.add(new CartItem(r.getLong(1), r.getLong(2), r.getLong(3), r.getString(4), r.getInt(5), r.getBigDecimal(6)));
            }
        }
        return out;
    }
    public boolean removeFromCart(long customerId, long productId) throws SQLException, IOException {
        validateIds(customerId, productId);
        try (Connection c = DBConnection.getConnection(); PreparedStatement p = c.prepareStatement("DELETE FROM cart WHERE customer_id = ? AND product_id = ?")) {
            p.setLong(1, customerId); p.setLong(2, productId);
            return p.executeUpdate() > 0;
        }
    }
    public BigDecimal calculateCartTotal(long customerId) throws SQLException, IOException {
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : findCartItems(customerId)) total = total.add(item.getLineTotal());
        return total;
    }
    private void validateIds(long customerId, long productId) {
        if (customerId <= 0 || productId <= 0) throw new IllegalArgumentException("Customer and product IDs must be positive.");
    }
}
