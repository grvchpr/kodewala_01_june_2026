package com.kodewala.ecommerce.dao;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.kodewala.ecommerce.config.DBConnection;
import com.kodewala.ecommerce.model.Customer;

public class CustomerDAO {
    public List<Customer> findAll() throws SQLException, IOException {
        List<Customer> out = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement p = c.prepareStatement("SELECT customer_id, full_name, email, phone FROM customers ORDER BY customer_id");
             ResultSet r = p.executeQuery()) {
            while (r.next()) out.add(map(r));
        }
        return out;
    }
    public Customer findById(long id) throws SQLException, IOException {
        if (id <= 0) throw new IllegalArgumentException("Customer ID must be positive.");
        try (Connection c = DBConnection.getConnection();
             PreparedStatement p = c.prepareStatement("SELECT customer_id, full_name, email, phone FROM customers WHERE customer_id = ?")) {
            p.setLong(1, id);
            try (ResultSet r = p.executeQuery()) { return r.next() ? map(r) : null; }
        }
    }
    public Customer findByEmail(String email) throws SQLException, IOException {
        if (email == null || email.isBlank()) throw new IllegalArgumentException("Email must not be blank.");
        try (Connection c = DBConnection.getConnection();
             PreparedStatement p = c.prepareStatement("SELECT customer_id, full_name, email, phone FROM customers WHERE email = ?")) {
            p.setString(1, email.trim());
            try (ResultSet r = p.executeQuery()) { return r.next() ? map(r) : null; }
        }
    }
    private Customer map(ResultSet r) throws SQLException {
        return new Customer(r.getLong("customer_id"), r.getString("full_name"), r.getString("email"), r.getString("phone"));
    }
}
