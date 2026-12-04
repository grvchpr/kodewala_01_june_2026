
package com.ecommerce.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.ecommerce.entity.Cart;

public class CartDAO {

    private static final String ADD_CART_ITEM =
            "INSERT INTO cart (customer_id, product_id, quantity) "
            + "VALUES (?, ?, ?) "
            + "ON DUPLICATE KEY UPDATE quantity = quantity + ?";

    private static final String FIND_CUSTOMER_CART =
            "SELECT cart_id, customer_id, product_id, quantity "
            + "FROM cart WHERE customer_id = ? ORDER BY cart_id";

    private static final String UPDATE_QUANTITY =
            "UPDATE cart SET quantity = ? "
            + "WHERE customer_id = ? AND product_id = ?";

    private static final String REMOVE_ITEM =
            "DELETE FROM cart WHERE customer_id = ? AND product_id = ?";

    private static final String CLEAR_CART =
            "DELETE FROM cart WHERE customer_id = ?";

    public void addItem(int customerId, int productId, int quantity)
            throws SQLException {

        String sql = ADD_CART_ITEM;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);
            statement.setInt(2, productId);
            statement.setInt(3, quantity);
            statement.setInt(4, quantity);

            statement.executeUpdate();
        }
    }

    public List<Cart> findByCustomerId(int customerId)
            throws SQLException {

        List<Cart> cartItems = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_CUSTOMER_CART)) {

            statement.setInt(1, customerId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    cartItems.add(new Cart(
                            resultSet.getInt("cart_id"),
                            resultSet.getInt("customer_id"),
                            resultSet.getInt("product_id"),
                            resultSet.getInt("quantity")
                    ));
                }
            }
        }

        return cartItems;
    }

    public boolean updateQuantity(int customerId, int productId,
                                  int quantity) throws SQLException {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(UPDATE_QUANTITY)) {

            statement.setInt(1, quantity);
            statement.setInt(2, customerId);
            statement.setInt(3, productId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean removeItem(int customerId, int productId)
            throws SQLException {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(REMOVE_ITEM)) {

            statement.setInt(1, customerId);
            statement.setInt(2, productId);

            return statement.executeUpdate() > 0;
        }
    }

    public void clearCart(int customerId) throws SQLException {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(CLEAR_CART)) {

            statement.setInt(1, customerId);
            statement.executeUpdate();
        }
    }
}
