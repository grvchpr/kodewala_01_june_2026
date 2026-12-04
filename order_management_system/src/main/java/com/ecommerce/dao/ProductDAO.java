
package com.ecommerce.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.ecommerce.entity.Products;

public class ProductDAO {

    private static final String INSERT_PRODUCT =
            "INSERT INTO products "
            + "(product_name, category, price, quantity, brand) "
            + "VALUES (?, ?, ?, ?, ?)";

    private static final String FIND_BY_ID =
            "SELECT product_id, product_name, category, "
            + "price, quantity, brand FROM products "
            + "WHERE product_id = ?";

    private static final String FIND_ALL =
            "SELECT product_id, product_name, category, "
            + "price, quantity, brand FROM products "
            + "ORDER BY product_id";

    private static final String SEARCH =
            "SELECT product_id, product_name, category, "
            + "price, quantity, brand FROM products "
            + "WHERE LOWER(product_name) LIKE ? "
            + "OR LOWER(category) LIKE ? "
            + "OR LOWER(brand) LIKE ? "
            + "ORDER BY product_name";

    private static final String UPDATE_PRICE =
            "UPDATE products SET price = ? WHERE product_id = ?";

    private static final String UPDATE_QUANTITY =
            "UPDATE products SET quantity = ? WHERE product_id = ?";

    private static final String DELETE_PRODUCT =
            "DELETE FROM products WHERE product_id = ?";

    public Products addProduct(Products product) throws SQLException {

        String sql = INSERT_PRODUCT;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, product.getProductName());
            statement.setString(2, product.getCategory());
            statement.setBigDecimal(3, product.getPrice());
            statement.setInt(4, product.getQuantity());
            statement.setString(5, product.getBrand());

            int rows = statement.executeUpdate();

            if (rows == 0) {
                throw new SQLException("Product insertion failed.");
            }

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    product.setProductId(keys.getInt(1));
                } else {
                    throw new SQLException(
                            "MySQL did not return the generated product ID.");
                }
            }
        }

        return product;
    }

    public Products findById(int productId) throws SQLException {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_ID)) {

            statement.setInt(1, productId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapProduct(resultSet);
                }
            }
        }

        return null;
    }

    public List<Products> findAll() throws SQLException {

        List<Products> products = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_ALL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                products.add(mapProduct(resultSet));
            }
        }

        return products;
    }

    public List<Products> search(String keyword) throws SQLException {

        List<Products> products = new ArrayList<>();
        String pattern = "%" + keyword.trim().toLowerCase() + "%";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SEARCH)) {

            statement.setString(1, pattern);
            statement.setString(2, pattern);
            statement.setString(3, pattern);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    products.add(mapProduct(resultSet));
                }
            }
        }

        return products;
    }

    public boolean updatePrice(int productId, BigDecimal price)
            throws SQLException {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(UPDATE_PRICE)) {

            statement.setBigDecimal(1, price);
            statement.setInt(2, productId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean updateQuantity(int productId, int quantity)
            throws SQLException {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(UPDATE_QUANTITY)) {

            statement.setInt(1, quantity);
            statement.setInt(2, productId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean reduceStock(int productId, int quantity)
            throws SQLException {

        String sql =
                "UPDATE products SET quantity = quantity - ? "
                + "WHERE product_id = ? AND quantity >= ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, quantity);
            statement.setInt(2, productId);
            statement.setInt(3, quantity);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean deleteProduct(int productId) throws SQLException {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(DELETE_PRODUCT)) {

            statement.setInt(1, productId);

            return statement.executeUpdate() > 0;
        }
    }

    private Products mapProduct(ResultSet resultSet)
            throws SQLException {

        return new Products(
                resultSet.getInt("product_id"),
                resultSet.getString("product_name"),
                resultSet.getString("category"),
                resultSet.getBigDecimal("price"),
                resultSet.getInt("quantity"),
                resultSet.getString("brand")
        );
    }
}
