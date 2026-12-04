
package com.ecommerce.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.ecommerce.entity.Customers;

public class CustomerDAO {

    private static final String INSERT_CUSTOMER =
            "INSERT INTO customers (name, email, mobile, address) "
            + "VALUES (?, ?, ?, ?)";

    private static final String FIND_BY_ID =
            "SELECT customer_id, name, email, mobile, address "
            + "FROM customers WHERE customer_id = ?";

    private static final String FIND_ALL =
            "SELECT customer_id, name, email, mobile, address "
            + "FROM customers ORDER BY customer_id";

    private static final String UPDATE_ADDRESS =
            "UPDATE customers SET address = ? WHERE customer_id = ?";

    private static final String DELETE_CUSTOMER =
            "DELETE FROM customers WHERE customer_id = ?";

    public Customers addCustomer(Customers customer)
            throws SQLException {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     INSERT_CUSTOMER, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, customer.getName());
            statement.setString(2, customer.getEmail());
            statement.setString(3, customer.getMobile());
            statement.setString(4, customer.getAddress());

            int rows = statement.executeUpdate();

            if (rows == 0) {
                throw new SQLException("Customer registration failed.");
            }

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    customer.setCustomerId(keys.getInt(1));
                } else {
                    throw new SQLException(
                            "MySQL did not return the generated customer ID.");
                }
            }
        }

        return customer;
    }

    public Customers findById(int customerId) throws SQLException {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_ID)) {

            statement.setInt(1, customerId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapCustomer(resultSet);
                }
            }
        }

        return null;
    }

    public List<Customers> findAll() throws SQLException {

        List<Customers> customers = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_ALL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                customers.add(mapCustomer(resultSet));
            }
        }

        return customers;
    }

    public boolean updateAddress(int customerId, String address)
            throws SQLException {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(UPDATE_ADDRESS)) {

            statement.setString(1, address);
            statement.setInt(2, customerId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean deleteCustomer(int customerId) throws SQLException {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(DELETE_CUSTOMER)) {

            statement.setInt(1, customerId);

            return statement.executeUpdate() > 0;
        }
    }

    private Customers mapCustomer(ResultSet resultSet)
            throws SQLException {

        return new Customers(
                resultSet.getInt("customer_id"),
                resultSet.getString("name"),
                resultSet.getString("email"),
                resultSet.getString("mobile"),
                resultSet.getString("address")
        );
    }
}
