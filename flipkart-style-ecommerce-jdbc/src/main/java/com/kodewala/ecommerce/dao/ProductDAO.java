package com.kodewala.ecommerce.dao;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.kodewala.ecommerce.config.DBConnection;
import com.kodewala.ecommerce.model.Product;

public class ProductDAO {
    public List<Product> findAll() throws SQLException, IOException {
        return query("SELECT product_id, product_name, description, price, stock_quantity FROM products ORDER BY product_id");
    }
    public List<Product> findAvailableProducts() throws SQLException, IOException {
        return query("SELECT product_id, product_name, description, price, stock_quantity FROM products WHERE stock_quantity > 0 ORDER BY product_id");
    }
    public Product findById(long id) throws SQLException, IOException {
        if (id <= 0) throw new IllegalArgumentException("Product ID must be positive.");
        try (Connection c = DBConnection.getConnection();
             PreparedStatement p = c.prepareStatement("SELECT product_id, product_name, description, price, stock_quantity FROM products WHERE product_id = ?")) {
            p.setLong(1, id);
            try (ResultSet r = p.executeQuery()) { return r.next() ? map(r) : null; }
        }
    }
    private List<Product> query(String sql) throws SQLException, IOException {
        List<Product> out = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql); ResultSet r = p.executeQuery()) {
            while (r.next()) out.add(map(r));
        }
        return out;
    }
    private Product map(ResultSet r) throws SQLException {
        return new Product(r.getLong("product_id"), r.getString("product_name"), r.getString("description"),
            r.getBigDecimal("price"), r.getInt("stock_quantity"));
    }
}
