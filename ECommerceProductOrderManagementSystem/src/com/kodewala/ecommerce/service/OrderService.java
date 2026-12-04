package com.kodewala.ecommerce.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.kodewala.ecommerce.exception.InsufficientStockException;
import com.kodewala.ecommerce.exception.InvalidOrderException;
import com.kodewala.ecommerce.exception.ProductNotFoundException;
import com.kodewala.ecommerce.model.CartItem;
import com.kodewala.ecommerce.model.Order;
import com.kodewala.ecommerce.model.OrderStatus;
import com.kodewala.ecommerce.model.Product;
import com.kodewala.ecommerce.repository.OrderRepository;
import com.kodewala.ecommerce.repository.ProductRepository;

public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CartService cartService;

    public OrderService(
            OrderRepository orderRepository,
            ProductRepository productRepository,
            CartService cartService) {

        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.cartService = cartService;
    }

    // Place order
    public Order placeOrder(int customerId) {

        List<CartItem> cartItems =
                cartService.viewCart(customerId);

        if (cartItems.isEmpty()) {
            throw new InvalidOrderException(
                    "Cannot place order. Cart is empty."
            );
        }

        validateStock(cartItems);

        reduceInventory(cartItems);

        double totalAmount =
                cartItems.stream()
                        .mapToDouble(CartItem::getTotalPrice)
                        .sum();

        int orderId = generateOrderId();

        Order order = new Order(
                orderId,
                customerId,
                new ArrayList<>(cartItems),
                totalAmount,
                OrderStatus.PLACED,
                LocalDateTime.now()
        );

        orderRepository.save(order);

        cartService.clearCart(customerId);

        return order;
    }

    // Validate stock for every cart item before changing inventory
    private void validateStock(List<CartItem> cartItems) {

        for (CartItem cartItem : cartItems) {

            Product product =
                    productRepository.findById(
                            cartItem.getProductId()
                    );

            if (product == null) {
                throw new ProductNotFoundException(
                        "Product with ID "
                                + cartItem.getProductId()
                                + " does not exist."
                );
            }

            if (cartItem.getQuantity() > product.getQuantity()) {
                throw new InsufficientStockException(
                        "Insufficient stock for product ID "
                                + product.getProductId()
                );
            }
        }
    }

    // Reduce inventory after successful stock validation
    private void reduceInventory(List<CartItem> cartItems) {

        for (CartItem cartItem : cartItems) {

            Product product =
                    productRepository.findById(
                            cartItem.getProductId()
                    );

            product.setQuantity(
                    product.getQuantity()
                            - cartItem.getQuantity()
            );
        }
    }

    // Generate a unique order ID
    private int generateOrderId() {

        return orderRepository.findAll()
                .stream()
                .mapToInt(Order::getOrderId)
                .max()
                .orElse(1000) + 1;
    }

    // Get order by ID
    public Order getOrderById(int orderId) {

        Order order = orderRepository.findById(orderId);

        if (order == null) {
            throw new InvalidOrderException(
                    "Order with ID " + orderId
                            + " does not exist."
            );
        }

        return order;
    }

    // Get all orders
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // Get all orders for a specific customer
    public List<Order> getOrdersByCustomer(int customerId) {

        return orderRepository.findAll()
                .stream()
                .filter(order ->
                        order.getCustomerId() == customerId)
                .toList();
    }

    // Update order status with valid status transitions
    public void updateOrderStatus(int orderId, OrderStatus newStatus) {

        if (newStatus == null) {
            throw new InvalidOrderException(
                    "Order status cannot be null."
            );
        }

        Order order = getOrderById(orderId);
        OrderStatus currentStatus = order.getOrderStatus();

        if (currentStatus == newStatus) {
            throw new InvalidOrderException(
                    "Order with ID " + orderId
                            + " is already " + newStatus + "."
            );
        }

        boolean validTransition = switch (currentStatus) {
            case PLACED ->
                    newStatus == OrderStatus.CONFIRMED
                            || newStatus == OrderStatus.CANCELLED;

            case CONFIRMED ->
                    newStatus == OrderStatus.SHIPPED
                            || newStatus == OrderStatus.CANCELLED;

            case SHIPPED ->
                    newStatus == OrderStatus.DELIVERED;

            case DELIVERED, CANCELLED -> false;
        };

        if (!validTransition) {
            throw new InvalidOrderException(
                    "Invalid order status transition: "
                            + currentStatus + " -> " + newStatus
            );
        }

        order.setOrderStatus(newStatus);
    }

    // Cancel order
    public void cancelOrder(int orderId) {
        updateOrderStatus(orderId, OrderStatus.CANCELLED);
    }
}
