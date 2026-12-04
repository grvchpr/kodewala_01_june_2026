package com.kodewala.ecommerce.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.kodewala.ecommerce.exception.InsufficientStockException;
import com.kodewala.ecommerce.exception.InvalidQuantityException;
import com.kodewala.ecommerce.exception.ProductNotFoundException;
import com.kodewala.ecommerce.model.CartItem;
import com.kodewala.ecommerce.model.Product;
import com.kodewala.ecommerce.repository.ProductRepository;

public class CartService {

    private ProductRepository productRepository;

    private Map<Integer, List<CartItem>> carts = new HashMap<>();

    public CartService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }
    
    // Add product to cart
    public void addToCart(int customerId, int productId, int quantity) {

        if (quantity <= 0) {
            throw new InvalidQuantityException(
                    "Quantity must be greater than zero."
            );
        }

        Product product = productRepository.findById(productId);

        if (product == null) {
            throw new ProductNotFoundException(
                    "Product with ID " + productId + " does not exist."
            );
        }

        List<CartItem> cartItems = carts.computeIfAbsent(
                customerId,
                id -> new ArrayList<>()
        );

        CartItem existingItem = cartItems.stream()
                .filter(item -> item.getProductId() == productId)
                .findFirst()
                .orElse(null);

        int existingQuantity = existingItem == null
                ? 0
                : existingItem.getQuantity();

        if (existingQuantity + quantity > product.getQuantity()) {
            throw new InsufficientStockException(
                    "Insufficient stock for product ID " + productId
            );
        }

        if (existingItem != null) {

            existingItem.setQuantity(existingQuantity + quantity);

            existingItem.setTotalPrice(
                    existingItem.getPrice()
                            * existingItem.getQuantity()
            );

        } else {

            CartItem cartItem = new CartItem(
                    product.getProductId(),
                    product.getProductName(),
                    product.getPrice(),
                    quantity
            );

            cartItems.add(cartItem);
        }
    }
    
    // Remove product from cart
    public void removeFromCart(int customerId, int productId) {

        List<CartItem> cartItems = carts.get(customerId);

        if (cartItems == null) {
            return;
        }

        cartItems.removeIf(
                item -> item.getProductId() == productId
        );
    }
    
    // Increase quantity of product in cart
    public void increaseQuantity(int customerId, int productId) {

        List<CartItem> cartItems = carts.get(customerId);

        if (cartItems == null) {
            return;
        }

        CartItem cartItem = cartItems.stream()
                .filter(item -> item.getProductId() == productId)
                .findFirst()
                .orElse(null);

        if (cartItem == null) {
            return;
        }

        Product product = productRepository.findById(productId);

        if (product == null) {
            throw new ProductNotFoundException(
                    "Product with ID " + productId + " does not exist."
            );
        }

        if (cartItem.getQuantity() + 1 > product.getQuantity()) {
            throw new InsufficientStockException(
                    "Insufficient stock for product ID " + productId
            );
        }

        cartItem.setQuantity(cartItem.getQuantity() + 1);

        cartItem.setTotalPrice(
                cartItem.getPrice() * cartItem.getQuantity()
        );
    }
    
    // Decrease quantity of product in cart
    public void decreaseQuantity(int customerId, int productId) {

        List<CartItem> cartItems = carts.get(customerId);

        if (cartItems == null) {
            return;
        }

        CartItem cartItem = cartItems.stream()
                .filter(item -> item.getProductId() == productId)
                .findFirst()
                .orElse(null);

        if (cartItem == null) {
            return;
        }

        if (cartItem.getQuantity() > 1) {

            cartItem.setQuantity(cartItem.getQuantity() - 1);

            cartItem.setTotalPrice(
                    cartItem.getPrice() * cartItem.getQuantity()
            );

        } else {

            cartItems.remove(cartItem);
        }
    }
    
    // View cart items
    public List<CartItem> viewCart(int customerId) {

        return new ArrayList<>(
                carts.getOrDefault(
                        customerId,
                        new ArrayList<>()
                )
        );
    }
    
    // Calculate total price of cart items
    public double calculateCartTotal(int customerId) {

        return viewCart(customerId)
                .stream()
                .mapToDouble(CartItem::getTotalPrice)
                .sum();
    }
    
    // Clear cart items
    public void clearCart(int customerId) {
        carts.remove(customerId);
    }

    // Merge guest cart into customer cart after login
    public void mergeCart(int guestCartId, int customerId) {

        List<CartItem> guestCart = carts.get(guestCartId);

        if (guestCart == null || guestCart.isEmpty()) {
            return;
        }

        for (CartItem item : guestCart) {

            addToCart(
                    customerId,
                    item.getProductId(),
                    item.getQuantity()
            );
        }

        carts.remove(guestCartId);
    }
}