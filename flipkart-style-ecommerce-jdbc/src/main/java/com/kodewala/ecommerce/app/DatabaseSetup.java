package com.kodewala.ecommerce.app;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.*;
import com.kodewala.ecommerce.config.DBConnection;

public class DatabaseSetup {
    public static void main(String[] args) {
        try { initializeSchema(); seedDemoData(); System.out.println("Database setup completed."); }
        catch (SQLException | IOException ex) { System.err.println("Setup failed: " + ex.getMessage()); ex.printStackTrace(); }
    }
    private static void initializeSchema() throws SQLException, IOException {
        try (Connection c = DBConnection.getConnection(); Statement s = c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS customers (customer_id BIGINT PRIMARY KEY AUTO_INCREMENT, full_name VARCHAR(120) NOT NULL, email VARCHAR(180) NOT NULL UNIQUE, phone VARCHAR(30)) ENGINE=InnoDB");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS products (product_id BIGINT PRIMARY KEY AUTO_INCREMENT, product_name VARCHAR(150) NOT NULL, description VARCHAR(500), price DECIMAL(10,2) NOT NULL CHECK(price >= 0), stock_quantity INT NOT NULL CHECK(stock_quantity >= 0)) ENGINE=InnoDB");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS orders (order_id BIGINT PRIMARY KEY AUTO_INCREMENT, customer_id BIGINT NOT NULL, total_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00 CHECK(total_amount >= 0), order_status VARCHAR(20) NOT NULL DEFAULT 'PLACED' CHECK(order_status IN ('PLACED','CONFIRMED','CANCELLED')), created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, CONSTRAINT fk_orders_customer FOREIGN KEY(customer_id) REFERENCES customers(customer_id) ON DELETE RESTRICT ON UPDATE CASCADE) ENGINE=InnoDB");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS order_items (order_item_id BIGINT PRIMARY KEY AUTO_INCREMENT, order_id BIGINT NOT NULL, product_id BIGINT NOT NULL, quantity INT NOT NULL CHECK(quantity > 0), unit_price DECIMAL(10,2) NOT NULL CHECK(unit_price >= 0), CONSTRAINT fk_order_items_order FOREIGN KEY(order_id) REFERENCES orders(order_id) ON DELETE CASCADE ON UPDATE CASCADE, CONSTRAINT fk_order_items_product FOREIGN KEY(product_id) REFERENCES products(product_id) ON DELETE RESTRICT ON UPDATE CASCADE, CONSTRAINT uq_order_product UNIQUE(order_id, product_id)) ENGINE=InnoDB");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS cart (cart_id BIGINT PRIMARY KEY AUTO_INCREMENT, customer_id BIGINT NOT NULL, product_id BIGINT NOT NULL, quantity INT NOT NULL CHECK(quantity > 0), CONSTRAINT uq_cart_customer_product UNIQUE(customer_id,product_id), CONSTRAINT fk_cart_customer FOREIGN KEY(customer_id) REFERENCES customers(customer_id) ON DELETE CASCADE ON UPDATE CASCADE, CONSTRAINT fk_cart_product FOREIGN KEY(product_id) REFERENCES products(product_id) ON DELETE RESTRICT ON UPDATE CASCADE) ENGINE=InnoDB");
        }
    }
    private static void seedDemoData() throws SQLException, IOException {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                seedCustomer(c, "Asha Sharma", "asha.demo@example.com", "9000000001");
                seedCustomer(c, "Rahul Verma", "rahul.demo@example.com", "9000000002");
                seedProduct(c, "Wireless Mouse", "Ergonomic wireless mouse", "799.00", 25);
                seedProduct(c, "Laptop Stand", "Adjustable laptop stand", "1499.00", 15);
                seedProduct(c, "USB-C Cable", "USB-C charging and data cable", "299.00", 40);
                c.commit();
            } catch (SQLException | RuntimeException ex) {
                try { c.rollback(); } catch (SQLException rollback) { ex.addSuppressed(rollback); }
                throw ex;
            }
        }
    }
    private static void seedCustomer(Connection c, String name, String email, String phone) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("SELECT customer_id FROM customers WHERE email = ?")) {
            p.setString(1, email); try (ResultSet r = p.executeQuery()) { if (r.next()) return; }
        }
        try (PreparedStatement p = c.prepareStatement("INSERT INTO customers(full_name,email,phone) VALUES(?,?,?)")) {
            p.setString(1,name); p.setString(2,email); p.setString(3,phone); p.executeUpdate();
        }
    }
    private static void seedProduct(Connection c, String name, String description, String price, int stock) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("SELECT product_id FROM products WHERE product_name = ?")) {
            p.setString(1,name); try (ResultSet r = p.executeQuery()) { if (r.next()) return; }
        }
        try (PreparedStatement p = c.prepareStatement("INSERT INTO products(product_name,description,price,stock_quantity) VALUES(?,?,?,?)")) {
            p.setString(1,name); p.setString(2,description); p.setBigDecimal(3,new BigDecimal(price)); p.setInt(4,stock); p.executeUpdate();
        }
    }
}
