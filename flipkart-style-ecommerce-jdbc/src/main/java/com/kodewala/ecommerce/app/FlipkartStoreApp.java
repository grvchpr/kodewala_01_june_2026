package com.kodewala.ecommerce.app;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;
import com.kodewala.ecommerce.dao.*;
import com.kodewala.ecommerce.exception.OrderException;
import com.kodewala.ecommerce.model.*;

public class FlipkartStoreApp {
    private final Scanner scanner = new Scanner(System.in);
    private final ProductDAO productDAO = new ProductDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final CartDAO cartDAO = new CartDAO();
    private final OrderDAO orderDAO = new OrderDAO();

    public static void main(String[] args) { new FlipkartStoreApp().run(); }

    private void run() {
        System.out.println("=== Flipkart-style Store (JDBC Console) ===");
        while (true) {
            System.out.println("\n1. Customers\n2. Browse products\n3. Product details\n4. Add to cart\n5. View cart\n6. Remove from cart\n7. Place order\n8. Order history\n9. Order items\n0. Exit");
            int choice = readInt("Select option: ");
            try {
                switch (choice) {
                    case 1 -> customerDAO.findAll().forEach(System.out::println);
                    case 2 -> productDAO.findAvailableProducts().forEach(System.out::println);
                    case 3 -> productDetails();
                    case 4 -> addToCart();
                    case 5 -> viewCart();
                    case 6 -> removeFromCart();
                    case 7 -> placeOrder();
                    case 8 -> orderHistory();
                    case 9 -> orderItems();
                    case 0 -> { System.out.println("Goodbye."); scanner.close(); return; }
                    default -> System.out.println("Invalid option.");
                }
            } catch (OrderException | IllegalArgumentException ex) {
                System.out.println("Request failed: " + ex.getMessage());
            } catch (SQLException | IOException ex) {
                System.out.println("Database/configuration error: " + ex.getMessage());
            }
        }
    }

    private void productDetails() throws SQLException, IOException {
        Product p = productDAO.findById(readLong("Product ID: "));
        System.out.println(p == null ? "Product not found." : p);
    }
    private void addToCart() throws SQLException, IOException {
        cartDAO.addToCart(readLong("Customer ID: "), readLong("Product ID: "), readInt("Quantity: "));
        System.out.println("Added to cart.");
    }
    private void viewCart() throws SQLException, IOException {
        long customerId = readLong("Customer ID: ");
        List<CartItem> items = cartDAO.findCartItems(customerId);
        if (items.isEmpty()) System.out.println("Cart is empty.");
        else items.forEach(System.out::println);
        BigDecimal total = cartDAO.calculateCartTotal(customerId);
        System.out.println("Cart total: ₹" + total);
    }
    private void removeFromCart() throws SQLException, IOException {
        boolean removed = cartDAO.removeFromCart(readLong("Customer ID: "), readLong("Product ID: "));
        System.out.println(removed ? "Item removed." : "Item not found.");
    }
    private void placeOrder() throws IOException {
        Order order = orderDAO.placeOrder(readLong("Customer ID: "));
        System.out.println("Order placed: " + order);
    }
    private void orderHistory() throws IOException {
        List<Order> orders = orderDAO.findOrderHistory(readLong("Customer ID: "));
        if (orders.isEmpty()) System.out.println("No orders found.");
        else orders.forEach(System.out::println);
    }
    private void orderItems() throws IOException {
        List<OrderItem> items = orderDAO.findOrderItems(readLong("Order ID: "));
        if (items.isEmpty()) System.out.println("No order items found.");
        else items.forEach(System.out::println);
    }
    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try { return Integer.parseInt(scanner.nextLine().trim()); }
            catch (NumberFormatException ex) { System.out.println("Enter a whole number."); }
        }
    }
    private long readLong(String prompt) {
        while (true) {
            System.out.print(prompt);
            try { return Long.parseLong(scanner.nextLine().trim()); }
            catch (NumberFormatException ex) { System.out.println("Enter a valid ID."); }
        }
    }
}
