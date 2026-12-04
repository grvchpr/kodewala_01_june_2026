
package com.ecommerce;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

import com.ecommerce.entity.Cart;
import com.ecommerce.entity.CartItems;
import com.ecommerce.entity.Customers;
import com.ecommerce.entity.OrderStatus;
import com.ecommerce.entity.Orders;
import com.ecommerce.entity.Products;
import com.ecommerce.exception.CustomerNotFoundException;
import com.ecommerce.exception.InsufficientStockException;
import com.ecommerce.exception.InvalidCustomerException;
import com.ecommerce.exception.InvalidProductException;
import com.ecommerce.exception.OrderNotFoundException;
import com.ecommerce.exception.ProductNotFoundException;
import com.ecommerce.service.CartService;
import com.ecommerce.service.CustomerService;
import com.ecommerce.service.OrderService;
import com.ecommerce.service.ProductService;
import com.ecommerce.util.ConsoleUI;

public class ECommerceApplication {

    private static final Scanner SCANNER = new Scanner(System.in);

    private static final CustomerService CUSTOMER_SERVICE =
            new CustomerService();

    private static final ProductService PRODUCT_SERVICE =
            new ProductService();

    private static final CartService CART_SERVICE =
            new CartService();

    private static final OrderService ORDER_SERVICE =
            new OrderService();

    public static void main(String[] args) {

        boolean running = true;

        while (running) {
            ConsoleUI.menu(
                    "E-Commerce Management System",
                    "1. Customer Management",
                    "2. Product Management",
                    "3. Browse and Search Products",
                    "4. Shopping Cart",
                    "5. Place Order / Checkout",
                    "6. Order History",
                    "7. Update Order Status",
                    "0. Exit"
            );

            int choice = readInt("Select an option: ");

            try {
                switch (choice) {
                    case 1:
                        customerMenu();
                        break;
                    case 2:
                        productMenu();
                        break;
                    case 3:
                        browseProducts();
                        break;
                    case 4:
                        cartMenu();
                        break;
                    case 5:
                        checkout();
                        break;
                    case 6:
                        orderHistory();
                        break;
                    case 7:
                        updateOrderStatus();
                        break;
                    case 0:
                        running = false;
                        ConsoleUI.header("Application Closed");
                        ConsoleUI.success("Thank you for using our application");
                        break;
                    default:
                        ConsoleUI.error("Invalid menu option.");
                }
            } catch (SQLException e) {
                ConsoleUI.error("Database operation failed: " + e.getMessage());
            } catch (InvalidCustomerException
                    | CustomerNotFoundException
                    | InvalidProductException
                    | ProductNotFoundException
                    | InsufficientStockException
                    | OrderNotFoundException e) {
                ConsoleUI.error(e.getMessage());
            } catch (IllegalArgumentException | IllegalStateException e) {
                ConsoleUI.error(e.getMessage());
            } catch (RuntimeException e) {
                ConsoleUI.error("Operation failed: " + e.getMessage());
            }
        }

        SCANNER.close();
    }

    // ---------------- CUSTOMER MANAGEMENT ----------------

    private static void customerMenu() throws SQLException {

        boolean back = false;

        while (!back) {
            ConsoleUI.menu(
                    "Customer Management",
                    "1. Register Customer",
                    "2. Retrieve Customer by ID",
                    "3. View All Customers",
                    "4. Update Customer Address",
                    "5. Delete Customer",
                    "0. Back to Main Menu"
            );

            int choice = readInt("Select an option: ");

            switch (choice) {
                case 1:
                    registerCustomer();
                    break;
                case 2:
                    retrieveCustomer();
                    break;
                case 3:
                    listCustomers();
                    break;
                case 4:
                    updateCustomerAddress();
                    break;
                case 5:
                    deleteCustomer();
                    break;
                case 0:
                    back = true;
                    break;
                default:
                    ConsoleUI.error("Invalid customer menu option.");
            }
        }
    }

    private static void registerCustomer() throws SQLException {

        ConsoleUI.header("Register Customer");

        Customers customer = new Customers();
        customer.setName(readText("Name: "));
        customer.setEmail(readText("Email: "));
        customer.setMobile(readText("Mobile: "));
        customer.setAddress(readText("Address: "));

        Customers saved = CUSTOMER_SERVICE.registerCustomer(customer);

        ConsoleUI.header("Customer Registered Successfully");
        printCustomer(saved);
        ConsoleUI.success("Customer saved to database");
    }

    private static void retrieveCustomer() throws SQLException {

        int id = readInt("Enter customer ID: ");
        Customers customer = CUSTOMER_SERVICE.getCustomerById(id);

        ConsoleUI.header("Customer Details");
        printCustomer(customer);
        ConsoleUI.success("Customer retrieved successfully");
    }

    private static void listCustomers() throws SQLException {

        List<Customers> customers = CUSTOMER_SERVICE.getAllCustomers();

        ConsoleUI.header("All Customers");

        if (customers.isEmpty()) {
            ConsoleUI.info("No customers found.");
            return;
        }

        for (Customers customer : customers) {
            printCustomer(customer);
            System.out.println();
        }
    }

    private static void updateCustomerAddress() throws SQLException {

        int id = readInt("Customer ID: ");
        String address = readText("New address: ");

        CUSTOMER_SERVICE.updateAddress(id, address);

        ConsoleUI.header("Address Updated");
        ConsoleUI.field("Customer ID", id);
        ConsoleUI.field("New Address", address);
        ConsoleUI.success("Customer address updated successfully");
    }

    private static void deleteCustomer() throws SQLException {

        int id = readInt("Customer ID to delete: ");

        if (!confirm("Delete customer " + id + "?")) {
            ConsoleUI.info("Delete cancelled.");
            return;
        }

        CUSTOMER_SERVICE.deleteCustomer(id);

        ConsoleUI.header("Customer Deleted");
        ConsoleUI.field("Customer ID", id);
        ConsoleUI.success("Customer deleted successfully");
    }

    private static void printCustomer(Customers customer) {

        ConsoleUI.field("Customer ID", customer.getCustomerId());
        ConsoleUI.field("Name", customer.getName());
        ConsoleUI.field("Email", customer.getEmail());
        ConsoleUI.field("Mobile", customer.getMobile());
        ConsoleUI.field("Address", customer.getAddress());
    }

    // ---------------- PRODUCT MANAGEMENT ----------------

    private static void productMenu() throws SQLException {

        boolean back = false;

        while (!back) {
            ConsoleUI.menu(
                    "Product Management",
                    "1. Add Product",
                    "2. Retrieve Product by ID",
                    "3. View All Products",
                    "4. Update Product Price",
                    "5. Update Product Stock",
                    "6. Delete Product",
                    "0. Back to Main Menu"
            );

            int choice = readInt("Select an option: ");

            switch (choice) {
                case 1:
                    addProduct();
                    break;
                case 2:
                    retrieveProduct();
                    break;
                case 3:
                    listProducts();
                    break;
                case 4:
                    updateProductPrice();
                    break;
                case 5:
                    updateProductStock();
                    break;
                case 6:
                    deleteProduct();
                    break;
                case 0:
                    back = true;
                    break;
                default:
                    ConsoleUI.error("Invalid product menu option.");
            }
        }
    }

    private static void addProduct() throws SQLException {

        ConsoleUI.header("Add Product");

        Products product = new Products();
        product.setProductName(readText("Product name: "));
        product.setCategory(readText("Category: "));
        product.setBrand(readText("Brand: "));
        product.setPrice(readMoney("Price: "));
        product.setQuantity(readInt("Initial stock: "));

        Products saved = PRODUCT_SERVICE.addProduct(product);

        ConsoleUI.header("Product Added Successfully");
        printProduct(saved);
        ConsoleUI.success("Product saved to database");
    }

    private static void retrieveProduct() throws SQLException {

        int id = readInt("Product ID: ");
        Products product = PRODUCT_SERVICE.getProductById(id);

        ConsoleUI.header("Product Details");
        printProduct(product);
        ConsoleUI.success("Product retrieved successfully");
    }

    private static void listProducts() throws SQLException {

        List<Products> products = PRODUCT_SERVICE.getAllProducts();

        ConsoleUI.header("All Products");

        if (products.isEmpty()) {
            ConsoleUI.info("No products found.");
            return;
        }

        for (Products product : products) {
            printProduct(product);
            System.out.println();
        }
    }

    private static void updateProductPrice() throws SQLException {

        int id = readInt("Product ID: ");
        BigDecimal price = readMoney("New price: ");

        PRODUCT_SERVICE.updatePrice(id, price);

        ConsoleUI.header("Product Price Updated");
        ConsoleUI.field("Product ID", id);
        ConsoleUI.field("New Price", "₹" + price);
        ConsoleUI.success("Product price updated successfully");
    }

    private static void updateProductStock() throws SQLException {

        int id = readInt("Product ID: ");
        int quantity = readInt("New stock quantity: ");

        PRODUCT_SERVICE.updateQuantity(id, quantity);

        ConsoleUI.header("Product Stock Updated");
        ConsoleUI.field("Product ID", id);
        ConsoleUI.field("Stock", quantity);
        ConsoleUI.success("Product stock updated successfully");
    }

    private static void deleteProduct() throws SQLException {

        int id = readInt("Product ID to delete: ");

        if (!confirm("Delete product " + id + "?")) {
            ConsoleUI.info("Delete cancelled.");
            return;
        }

        PRODUCT_SERVICE.deleteProduct(id);

        ConsoleUI.header("Product Deleted");
        ConsoleUI.field("Product ID", id);
        ConsoleUI.success("Product deleted successfully");
    }

    private static void printProduct(Products product) {

        ConsoleUI.field("Product ID", product.getProductId());
        ConsoleUI.field("Product Name", product.getProductName());
        ConsoleUI.field("Category", product.getCategory());
        ConsoleUI.field("Brand", product.getBrand());
        ConsoleUI.field("Price", "₹" + product.getPrice());
        ConsoleUI.field("Stock", product.getQuantity());
    }

    // ---------------- BROWSE AND SEARCH ----------------

    private static void browseProducts() throws SQLException {

        ConsoleUI.menu(
                "Browse Products",
                "1. Show All Products",
                "2. Search by Name, Category or Brand",
                "3. Search by Category",
                "4. Search by Brand",
                "5. Search by Price Range",
                "0. Back to Main Menu"
        );

        int choice = readInt("Select an option: ");
        List<Products> results;

        switch (choice) {
            case 1:
                results = PRODUCT_SERVICE.getAllProducts();
                break;
            case 2:
                results = PRODUCT_SERVICE.searchProducts(
                        readText("Search keyword: "));
                break;
            case 3:
                results = PRODUCT_SERVICE.searchByCategory(
                        readText("Category: "));
                break;
            case 4:
                results = PRODUCT_SERVICE.searchByBrand(
                        readText("Brand: "));
                break;
            case 5:
                BigDecimal min = readMoney("Minimum price: ");
                BigDecimal max = readMoney("Maximum price: ");
                results = PRODUCT_SERVICE.searchByPriceRange(min, max);
                break;
            case 0:
                return;
            default:
                ConsoleUI.error("Invalid browse option.");
                return;
        }

        ConsoleUI.header("Product Search Results");

        if (results.isEmpty()) {
            ConsoleUI.info("No matching products found.");
            return;
        }

        for (Products product : results) {
            printProduct(product);
            System.out.println();
        }

        ConsoleUI.success("Search completed");
    }

    // ---------------- CART ----------------

    private static void cartMenu() throws SQLException {

        ConsoleUI.menu(
                "Shopping Cart",
                "1. View Cart",
                "2. Add Product to Cart",
                "3. Update Cart Quantity",
                "4. Remove Product from Cart",
                "5. Clear Cart",
                "0. Back to Main Menu"
        );

        int choice = readInt("Select an option: ");

        switch (choice) {
            case 1:
                viewCart();
                break;
            case 2:
                addToCart();
                break;
            case 3:
                updateCartQuantity();
                break;
            case 4:
                removeFromCart();
                break;
            case 5:
                clearCart();
                break;
            case 0:
                return;
            default:
                ConsoleUI.error("Invalid cart menu option.");
        }
    }

    private static void viewCart() throws SQLException {

        int customerId = readInt("Customer ID: ");
        List<Cart> items = CART_SERVICE.getCart(customerId);

        ConsoleUI.header("Shopping Cart");
        ConsoleUI.field("Customer ID", customerId);

        if (items.isEmpty()) {
            ConsoleUI.info("Your cart is empty.");
            ConsoleUI.success("Cart retrieved successfully");
            return;
        }

        BigDecimal total = BigDecimal.ZERO;

        for (Cart item : items) {
            Products product = PRODUCT_SERVICE.getProductById(
                    item.getProductId());

            BigDecimal subtotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));

            total = total.add(subtotal);

            ConsoleUI.section("Cart Item");
            ConsoleUI.field("Cart ID", item.getCartId());
            ConsoleUI.field("Product", product.getProductName());
            ConsoleUI.field("Quantity", item.getQuantity());
            ConsoleUI.field("Unit Price", "₹" + product.getPrice());
            ConsoleUI.field("Subtotal", "₹" + subtotal);
        }

        ConsoleUI.section("Cart Summary");
        ConsoleUI.field("Total", "₹" + total);
        ConsoleUI.success("Cart retrieved successfully");
    }

    private static void addToCart() throws SQLException {

        int customerId = readInt("Customer ID: ");
        int productId = readInt("Product ID: ");
        int quantity = readInt("Quantity: ");

        CART_SERVICE.addToCart(customerId, productId, quantity);

        ConsoleUI.header("Product Added to Cart");
        ConsoleUI.field("Customer ID", customerId);
        ConsoleUI.field("Product ID", productId);
        ConsoleUI.field("Quantity Added", quantity);
        ConsoleUI.success("Cart updated successfully");
    }

    private static void updateCartQuantity() throws SQLException {

        int customerId = readInt("Customer ID: ");
        int productId = readInt("Product ID: ");
        int quantity = readInt("New quantity: ");

        CART_SERVICE.updateCartQuantity(
                customerId, productId, quantity);

        ConsoleUI.header("Cart Quantity Updated");
        ConsoleUI.field("Product ID", productId);
        ConsoleUI.field("New Quantity", quantity);
        ConsoleUI.success("Cart updated successfully");
    }

    private static void removeFromCart() throws SQLException {

        int customerId = readInt("Customer ID: ");
        int productId = readInt("Product ID to remove: ");

        CART_SERVICE.removeFromCart(customerId, productId);

        ConsoleUI.header("Cart Item Removed");
        ConsoleUI.field("Product ID", productId);
        ConsoleUI.success("Item removed successfully");
    }

    private static void clearCart() throws SQLException {

        int customerId = readInt("Customer ID: ");

        if (!confirm("Clear the cart for customer " + customerId + "?")) {
            ConsoleUI.info("Clear operation cancelled.");
            return;
        }

        CART_SERVICE.clearCart(customerId);

        ConsoleUI.header("Cart Cleared");
        ConsoleUI.success("All cart items removed");
    }

    // ---------------- CHECKOUT ----------------

    private static void checkout() throws SQLException {

        int customerId = readInt("Customer ID for checkout: ");

        List<Cart> items = CART_SERVICE.getCart(customerId);

        if (items.isEmpty()) {
            ConsoleUI.header("Checkout");
            ConsoleUI.error("Your cart is empty. Add products first.");
            return;
        }

        if (!confirm("Place order for customer " + customerId + "?")) {
            ConsoleUI.info("Checkout cancelled.");
            return;
        }

        Orders order = ORDER_SERVICE.placeOrder(customerId);

        ConsoleUI.header("Order Placed Successfully");
        ConsoleUI.field("Order ID", order.getOrderId());
        ConsoleUI.field("Customer ID", order.getCustomerId());
        ConsoleUI.field("Order Total", "₹" + order.getTotalAmount());
        ConsoleUI.field("Status", order.getOrderStatus());
        ConsoleUI.field("Order Date", order.getOrderDate());

        ConsoleUI.section("Order Items");

        List<CartItems> orderItems =
                ORDER_SERVICE.getOrderItems(order.getOrderId());

        for (CartItems item : orderItems) {
            Products product =
                    PRODUCT_SERVICE.getProductById(item.getProductId());

            ConsoleUI.field("Product", product.getProductName());
            ConsoleUI.field("Quantity", item.getQuantity());
            ConsoleUI.field("Unit Price", "₹" + item.getPrice());
            ConsoleUI.field("Subtotal", "₹" + item.getSubtotal());
        }

        ConsoleUI.success("Checkout completed successfully");
    }

    // ---------------- ORDER HISTORY ----------------

    private static void orderHistory() throws SQLException {

        int customerId = readInt("Customer ID: ");
        List<Orders> orders = ORDER_SERVICE.getOrderHistory(customerId);

        ConsoleUI.header("Order History");
        ConsoleUI.field("Customer ID", customerId);

        if (orders.isEmpty()) {
            ConsoleUI.info("No order history found.");
            return;
        }

        for (Orders order : orders) {
            ConsoleUI.section("Order #" + order.getOrderId());
            ConsoleUI.field("Total", "₹" + order.getTotalAmount());
            ConsoleUI.field("Status", order.getOrderStatus());
            ConsoleUI.field("Date", order.getOrderDate());
        }

        ConsoleUI.success("Order history retrieved successfully");
    }

    // ---------------- ORDER STATUS ----------------

    private static void updateOrderStatus() throws SQLException {

        int orderId = readInt("Order ID: ");

        ConsoleUI.menu(
                "Select New Order Status",
                "1. CONFIRMED",
                "2. SHIPPED",
                "3. OUTFORDELIVERY",
                "4. DELIVERED",
                "5. CANCELLED"
        );

        int choice = readInt("Select status: ");
        OrderStatus status;

        switch (choice) {
            case 1:
                status = OrderStatus.CONFIRMED;
                break;
            case 2:
                status = OrderStatus.SHIPPED;
                break;
            case 3:
                status = OrderStatus.OUTFORDELIVERY;
                break;
            case 4:
                status = OrderStatus.DELIVERED;
                break;
            case 5:
                status = OrderStatus.CANCELLED;
                break;
            default:
                ConsoleUI.error("Invalid status option.");
                return;
        }

        ORDER_SERVICE.updateOrderStatus(orderId, status);

        ConsoleUI.header("Order Status Updated");
        ConsoleUI.field("Order ID", orderId);
        ConsoleUI.field("New Status", status);
        ConsoleUI.success("Order status updated successfully");
    }

    // ---------------- INPUT HELPERS ----------------

    private static String readText(String prompt) {

        System.out.print(prompt);
        return SCANNER.nextLine().trim();
    }

    private static int readInt(String prompt) {

        while (true) {
            System.out.print(prompt);
            String input = SCANNER.nextLine().trim();

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                ConsoleUI.error("Please enter a valid integer.");
            }
        }
    }

    private static BigDecimal readMoney(String prompt) {

        while (true) {
            System.out.print(prompt);
            String input = SCANNER.nextLine().trim();

            try {
                return new BigDecimal(input);
            } catch (NumberFormatException e) {
                ConsoleUI.error("Please enter a valid amount.");
            }
        }
    }

    private static boolean confirm(String prompt) {

        while (true) {
            String answer = readText(prompt + " (y/n): ");

            if ("y".equalsIgnoreCase(answer)
                    || "yes".equalsIgnoreCase(answer)) {
                return true;
            }

            if ("n".equalsIgnoreCase(answer)
                    || "no".equalsIgnoreCase(answer)) {
                return false;
            }

            ConsoleUI.error("Enter y or n.");
        }
    }
}
