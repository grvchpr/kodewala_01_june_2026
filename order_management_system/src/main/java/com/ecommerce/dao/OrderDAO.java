
package com.ecommerce.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.ecommerce.entity.Cart;
import com.ecommerce.entity.CartItems;
import com.ecommerce.entity.Orders;
import com.ecommerce.entity.Products;

public class OrderDAO {

    private static final String INSERT_ORDER =
            "INSERT INTO orders (customer_id, total_amount, order_status) "
            + "VALUES (?, ?, ?)";

    private static final String INSERT_ORDER_ITEM =
            "INSERT INTO order_items "
            + "(order_id, product_id, quantity, price, subtotal) "
            + "VALUES (?, ?, ?, ?, ?)";

    private static final String FIND_ORDER_BY_ID =
            "SELECT order_id, customer_id, total_amount, "
            + "order_status, order_date FROM orders WHERE order_id = ?";

    private static final String FIND_CUSTOMER_ORDERS =
            "SELECT order_id, customer_id, total_amount, "
            + "order_status, order_date FROM orders "
            + "WHERE customer_id = ? ORDER BY order_date DESC";

    private static final String FIND_ALL_ORDERS =
            "SELECT order_id, customer_id, total_amount, "
            + "order_status, order_date FROM orders "
            + "ORDER BY order_date DESC";

    private static final String FIND_ORDER_ITEMS =
            "SELECT order_item_id, order_id, product_id, "
            + "quantity, price, subtotal FROM order_items "
            + "WHERE order_id = ?";

    private static final String LOCK_PRODUCT =
            "SELECT product_id, product_name, category, price, "
            + "quantity, brand FROM products "
            + "WHERE product_id = ? FOR UPDATE";

    private static final String REDUCE_STOCK =
            "UPDATE products SET quantity = quantity - ? "
            + "WHERE product_id = ? AND quantity >= ?";

    private static final String CLEAR_CART =
            "DELETE FROM cart WHERE customer_id = ?";

    /*
     * Places an order atomically:
     * 1. Locks and validates products.
     * 2. Inserts the order.
     * 3. Batch-inserts order items.
     * 4. Reduces inventory.
     * 5. Clears the customer's cart.
     *
     * Any SQL failure rolls back all database changes.
     */
    public Orders placeOrder(int customerId) throws SQLException {

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                List<Cart> cartItems = loadCart(connection, customerId);

                if (cartItems.isEmpty()) {
                    throw new SQLException(
                            "Cannot place an order: the cart is empty.");
                }

                List<Products> products = new ArrayList<>();
                BigDecimal totalAmount = BigDecimal.ZERO;

                // Lock products in ascending ID order to reduce
                // the risk of concurrent checkouts deadlocking.
                cartItems.sort((a, b) ->
                        Integer.compare(a.getProductId(), b.getProductId()));

                for (Cart item : cartItems) {
                    if (item.getQuantity() <= 0) {
                        throw new SQLException(
                                "Invalid cart quantity for product ID "
                                + item.getProductId());
                    }

                    Products product =
                            lockProduct(connection, item.getProductId());

                    if (product == null) {
                        throw new SQLException(
                                "Product not found: " + item.getProductId());
                    }

                    if (product.getQuantity() < item.getQuantity()) {
                        throw new SQLException(
                                "Insufficient stock for "
                                + product.getProductName()
                                + ". Available: " + product.getQuantity()
                                + ", requested: " + item.getQuantity());
                    }

                    products.add(product);

                    BigDecimal subtotal = product.getPrice().multiply(
                            BigDecimal.valueOf(item.getQuantity()));

                    totalAmount = totalAmount.add(subtotal);
                }

                int orderId = insertOrder(
                        connection, customerId, totalAmount);

                // Batch insert all items belonging to the order.
                try (PreparedStatement statement =
                        connection.prepareStatement(INSERT_ORDER_ITEM)) {

                    for (int i = 0; i < cartItems.size(); i++) {
                        Cart item = cartItems.get(i);
                        Products product = products.get(i);

                        BigDecimal subtotal = product.getPrice().multiply(
                                BigDecimal.valueOf(item.getQuantity()));

                        statement.setInt(1, orderId);
                        statement.setInt(2, product.getProductId());
                        statement.setInt(3, item.getQuantity());
                        statement.setBigDecimal(4, product.getPrice());
                        statement.setBigDecimal(5, subtotal);
                        statement.addBatch();
                    }

                    statement.executeBatch();
                }

                // Reduce stock only after validating all cart items.
                try (PreparedStatement statement =
                        connection.prepareStatement(REDUCE_STOCK)) {

                    for (Cart item : cartItems) {
                        statement.setInt(1, item.getQuantity());
                        statement.setInt(2, item.getProductId());
                        statement.setInt(3, item.getQuantity());

                        int updated = statement.executeUpdate();

                        if (updated != 1) {
                            throw new SQLException(
                                    "Stock changed during checkout for "
                                    + "product ID " + item.getProductId());
                        }
                    }
                }

                try (PreparedStatement statement =
                        connection.prepareStatement(CLEAR_CART)) {

                    statement.setInt(1, customerId);
                    statement.executeUpdate();
                }

                connection.commit();

                return findById(orderId);

            } catch (SQLException | RuntimeException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                throw e;
            } finally {
                try {
                    connection.setAutoCommit(true);
                } catch (SQLException ignored) {
                    // Connection closes immediately after this method.
                }
            }
        }
    }

    private List<Cart> loadCart(Connection connection, int customerId)
            throws SQLException {

        String sql =
                "SELECT cart_id, customer_id, product_id, quantity "
                + "FROM cart WHERE customer_id = ? ORDER BY product_id";

        List<Cart> items = new ArrayList<>();

        try (PreparedStatement statement =
                connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    items.add(new Cart(
                            rs.getInt("cart_id"),
                            rs.getInt("customer_id"),
                            rs.getInt("product_id"),
                            rs.getInt("quantity")
                    ));
                }
            }
        }

        return items;
    }

    private Products lockProduct(Connection connection, int productId)
            throws SQLException {

        try (PreparedStatement statement =
                connection.prepareStatement(LOCK_PRODUCT)) {

            statement.setInt(1, productId);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return new Products(
                            rs.getInt("product_id"),
                            rs.getString("product_name"),
                            rs.getString("category"),
                            rs.getBigDecimal("price"),
                            rs.getInt("quantity"),
                            rs.getString("brand")
                    );
                }
            }
        }

        return null;
    }

    private int insertOrder(Connection connection, int customerId,
                            BigDecimal totalAmount) throws SQLException {

        try (PreparedStatement statement = connection.prepareStatement(
                INSERT_ORDER, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, customerId);
            statement.setBigDecimal(2, totalAmount);
            statement.setString(3, "PLACED");

            int rows = statement.executeUpdate();

            if (rows != 1) {
                throw new SQLException("Order insertion failed.");
            }

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        throw new SQLException("MySQL did not return the order ID.");
    }

    public Orders findById(int orderId) throws SQLException {

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_ORDER_BY_ID)) {

            statement.setInt(1, orderId);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapOrder(rs);
                }
            }
        }

        return null;
    }

    public List<Orders> findByCustomerId(int customerId)
            throws SQLException {

        List<Orders> orders = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_CUSTOMER_ORDERS)) {

            statement.setInt(1, customerId);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapOrder(rs));
                }
            }
        }

        return orders;
    }

    public List<Orders> findAll() throws SQLException {

        List<Orders> orders = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_ALL_ORDERS);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                orders.add(mapOrder(rs));
            }
        }

        return orders;
    }

    public List<CartItems> findOrderItems(int orderId)
            throws SQLException {

        List<CartItems> items = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_ORDER_ITEMS)) {

            statement.setInt(1, orderId);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    items.add(new CartItems(
                            rs.getInt("order_item_id"),
                            rs.getInt("order_id"),
                            rs.getInt("product_id"),
                            rs.getInt("quantity"),
                            rs.getBigDecimal("price"),
                            rs.getBigDecimal("subtotal")
                    ));
                }
            }
        }

        return items;
    }
    

public boolean updateStatus(int orderId, String newStatus)
        throws java.sql.SQLException {

    String sql = "UPDATE orders SET order_status = ? WHERE order_id = ?";

    try (java.sql.Connection connection =
                 DBConnection.getConnection();
         java.sql.PreparedStatement statement =
                 connection.prepareStatement(sql)) {

        statement.setString(1, newStatus);
        statement.setInt(2, orderId);

        return statement.executeUpdate() > 0;
    }
}


    private Orders mapOrder(ResultSet rs) throws SQLException {
        return new Orders(
                rs.getInt("order_id"),
                rs.getInt("customer_id"),
                rs.getBigDecimal("total_amount"),
                rs.getString("order_status"),
                rs.getTimestamp("order_date")
        );
    }
}
