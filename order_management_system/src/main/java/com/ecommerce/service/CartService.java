
package com.ecommerce.service;

import java.sql.SQLException;
import java.util.List;

import com.ecommerce.dao.CartDAO;
import com.ecommerce.dao.CustomerDAO;
import com.ecommerce.dao.ProductDAO;
import com.ecommerce.entity.Cart;
import com.ecommerce.entity.Customers;
import com.ecommerce.entity.Products;
import com.ecommerce.exception.CustomerNotFoundException;
import com.ecommerce.exception.InsufficientStockException;
import com.ecommerce.exception.InvalidCustomerException;
import com.ecommerce.exception.InvalidProductException;
import com.ecommerce.exception.ProductNotFoundException;

public class CartService {

    private final CartDAO cartDAO = new CartDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final ProductDAO productDAO = new ProductDAO();

    // Add a product to a customer's cart
    public void addToCart(int customerId, int productId, int quantity)
            throws SQLException {

        validateCustomerId(customerId);
        validateProductId(productId);
        validateQuantity(quantity);

        Customers customer = customerDAO.findById(customerId);

        if (customer == null) {
            throw new CustomerNotFoundException(
                    "Customer not found with ID: " + customerId);
        }

        Products product = productDAO.findById(productId);

        if (product == null) {
            throw new ProductNotFoundException(
                    "Product not found with ID: " + productId);
        }

        List<Cart> cartItems = cartDAO.findByCustomerId(customerId);

        int existingQuantity = 0;

        for (Cart item : cartItems) {
            if (item.getProductId() == productId) {
                existingQuantity = item.getQuantity();
                break;
            }
        }

        long requestedTotal = (long) existingQuantity + quantity;

        if (requestedTotal > product.getQuantity()) {
            throw new InsufficientStockException(
                    "Insufficient stock for product: "
                            + product.getProductName()
                            + ". Available stock: " + product.getQuantity()
                            + ", already in cart: " + existingQuantity
                            + ", additional quantity requested: " + quantity);
        }

        cartDAO.addItem(customerId, productId, quantity);
    }

    // View a customer's cart
    public List<Cart> getCart(int customerId)
            throws SQLException {

        validateCustomerId(customerId);
        ensureCustomerExists(customerId);

        return cartDAO.findByCustomerId(customerId);
    }

    // Update the quantity of an existing cart item
    public void updateCartQuantity(
            int customerId, int productId, int newQuantity)
            throws SQLException {

        validateCustomerId(customerId);
        validateProductId(productId);
        validateQuantity(newQuantity);

        ensureCustomerExists(customerId);

        Products product = productDAO.findById(productId);

        if (product == null) {
            throw new ProductNotFoundException(
                    "Product not found with ID: " + productId);
        }

        List<Cart> cartItems = cartDAO.findByCustomerId(customerId);

        boolean itemExists = false;

        for (Cart item : cartItems) {
            if (item.getProductId() == productId) {
                itemExists = true;
                break;
            }
        }

        if (!itemExists) {
            throw new InvalidProductException(
                    "Product ID " + productId
                            + " is not present in this customer's cart.");
        }

        if (newQuantity > product.getQuantity()) {
            throw new InsufficientStockException(
                    "Requested quantity exceeds available stock. "
                            + "Available stock: " + product.getQuantity());
        }

        cartDAO.updateQuantity(customerId, productId, newQuantity);
    }

    // Remove a product from a customer's cart
    public void removeFromCart(int customerId, int productId)
            throws SQLException {

        validateCustomerId(customerId);
        validateProductId(productId);
        ensureCustomerExists(customerId);

        List<Cart> cartItems = cartDAO.findByCustomerId(customerId);

        boolean itemExists = false;

        for (Cart item : cartItems) {
            if (item.getProductId() == productId) {
                itemExists = true;
                break;
            }
        }

        if (!itemExists) {
            throw new InvalidProductException(
                    "Product ID " + productId
                            + " is not present in this customer's cart.");
        }

        cartDAO.removeItem(customerId, productId);
    }

    // Clear all items from a customer's cart
    public void clearCart(int customerId)
            throws SQLException {

        validateCustomerId(customerId);
        ensureCustomerExists(customerId);

        cartDAO.clearCart(customerId);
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

    private void validateProductId(int productId) {

        if (productId <= 0) {
            throw new InvalidProductException(
                    "Product ID must be positive.");
        }
    }

    private void validateQuantity(int quantity) {

        if (quantity <= 0) {
            throw new InvalidProductException(
                    "Quantity must be greater than zero.");
        }
    }
}
