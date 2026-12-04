package com.kodewala.ecommerce.main;

import java.util.List;
import java.util.Scanner;

import com.kodewala.ecommerce.exception.CustomerNotFoundException;
import com.kodewala.ecommerce.exception.InsufficientStockException;
import com.kodewala.ecommerce.exception.InvalidOrderException;
import com.kodewala.ecommerce.exception.InvalidQuantityException;
import com.kodewala.ecommerce.exception.ProductNotFoundException;
import com.kodewala.ecommerce.model.CartItem;
import com.kodewala.ecommerce.model.Customer;
import com.kodewala.ecommerce.model.Order;
import com.kodewala.ecommerce.model.OrderStatus;
import com.kodewala.ecommerce.model.Product;
import com.kodewala.ecommerce.repository.CustomerRepository;
import com.kodewala.ecommerce.repository.OrderRepository;
import com.kodewala.ecommerce.repository.ProductRepository;
import com.kodewala.ecommerce.service.CartService;
import com.kodewala.ecommerce.service.CustomerService;
import com.kodewala.ecommerce.service.OrderService;
import com.kodewala.ecommerce.service.ProductService;

public class EcommerceApplication {

    private static final int GUEST_CART_ID = 0;

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        // Repositories
        ProductRepository productRepository = new ProductRepository();
        CustomerRepository customerRepository = new CustomerRepository();
        OrderRepository orderRepository = new OrderRepository();

        // Services
        ProductService productService = new ProductService(productRepository);
        CustomerService customerService = new CustomerService(customerRepository);
        CartService cartService = new CartService(productRepository);
        OrderService orderService =
                new OrderService(orderRepository, productRepository, cartService);

        // Main menu
        while (true) {

            printMainMenu();

            System.out.print("Enter your choice: ");
            int choice = scanner.nextInt();

            switch (choice) {

                case 1:
                    showAdminMenu(
                            scanner,
                            productService,
                            customerService,
                            orderService
                    );
                    break;

                case 2:
                    showCustomerMenu(
                            scanner,
                            productService,
                            customerService,
                            cartService,
                            orderService
                    );
                    break;

                case 3:
                    System.out.println("\nThank you for using E-Commerce System.");
                    scanner.close();
                    return;

                default:
                    System.out.println("\nInvalid choice. Please try again.");
            }
        }
    }

    private static void printMainMenu() {
        System.out.println("\n========================================");
        System.out.println("          E-COMMERCE SYSTEM");
        System.out.println("========================================");
        System.out.println("1. Admin");
        System.out.println("2. Customer");
        System.out.println("3. Exit");
        System.out.println("========================================");
    }

    // ============================================================
    // ADMIN MENU
    // ============================================================

    private static void showAdminMenu(
            Scanner scanner,
            ProductService productService,
            CustomerService customerService,
            OrderService orderService) {

        while (true) {

            System.out.println("\n========================================");
            System.out.println("              ADMIN MENU");
            System.out.println("========================================");
            System.out.println("1. Add Product");
            System.out.println("2. View Products");
            System.out.println("3. Search Product");
            System.out.println("4. Update Product");
            System.out.println("5. Delete Product");
            System.out.println("6. View Customers");
            System.out.println("7. Customer Management");
            System.out.println("8. View All Orders");
            System.out.println("9. Update Order Status");
            System.out.println("10. Exit");
            System.out.println("========================================");

            System.out.print("Enter your choice: ");
            int choice = scanner.nextInt();

            switch (choice) {

                case 1:
                    addProduct(scanner, productService);
                    break;

                case 2:
                    viewAllProducts(productService);
                    break;

                case 3:
                    showAdminProductSearchMenu(scanner, productService);
                    break;

                case 4:
                    showUpdateProductMenu(scanner, productService);
                    break;

                case 5:
                    deleteProduct(scanner, productService);
                    break;

                case 6:
                    viewAllCustomers(customerService);
                    break;

                case 7:
                    showCustomerManagementMenu(
                            scanner,
                            customerService
                    );
                    break;

                case 8:
                    viewAllOrders(orderService);
                    break;

                case 9:
                    updateOrderStatus(scanner, orderService);
                    break;

                case 10:
                    return;

                default:
                    System.out.println("\nInvalid choice. Please try again.");
            }
        }
    }

    private static void addProduct(
            Scanner scanner,
            ProductService productService) {

        System.out.println("\n========== ADD PRODUCT ==========");
        scanner.nextLine();

        System.out.print("Enter Product Name: ");
        String productName = scanner.nextLine();

        System.out.print("Enter Category: ");
        String category = scanner.nextLine();

        System.out.print("Enter Price: ");
        double price = scanner.nextDouble();

        System.out.print("Enter Quantity: ");
        int quantity = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Enter Brand: ");
        String brand = scanner.nextLine();

        Product product = new Product(
                0,
                productName,
                category,
                price,
                quantity,
                brand
        );

        try {
            Product savedProduct = productService.addProduct(product);

            System.out.println("\nProduct added successfully.");
            System.out.println(
                    "Generated Product ID : "
                            + savedProduct.getProductId()
            );

        } catch (IllegalArgumentException e) {
            System.out.println(
                    "\nUnable to add product: " + e.getMessage()
            );
        }
    }

    private static void viewAllProducts(ProductService productService) {

        List<Product> products = productService.getAllProducts();

        if (products.isEmpty()) {
            System.out.println("\nNo products available.");
            return;
        }

        System.out.println("\n========== ALL PRODUCTS ==========");

        for (Product product : products) {
            System.out.println(product);
        }
    }

    private static void showAdminProductSearchMenu(
            Scanner scanner,
            ProductService productService) {

        while (true) {

            System.out.println("\n========== SEARCH PRODUCT ==========");
            System.out.println("1. Search by ID");
            System.out.println("2. Search by Name");
            System.out.println("3. Search by Category");
            System.out.println("4. Back");
            System.out.println("===================================");

            System.out.print("Enter your choice: ");
            int searchChoice = scanner.nextInt();
            scanner.nextLine();

            switch (searchChoice) {

                case 1:
                    searchProductById(scanner, productService);
                    break;

                case 2:
                    searchProductByName(scanner, productService);
                    break;

                case 3:
                    searchProductByCategory(scanner, productService);
                    break;

                case 4:
                    return;

                default:
                    System.out.println("\nInvalid choice. Please try again.");
            }
        }
    }

    private static void searchProductById(
            Scanner scanner,
            ProductService productService) {

        System.out.print("Enter Product ID: ");
        int productId = scanner.nextInt();
        scanner.nextLine();

        try {
            Product product = productService.getProductById(productId);
            System.out.println(product);

        } catch (ProductNotFoundException e) {
            System.out.println("\n" + e.getMessage());
        }
    }

    private static void searchProductByName(
            Scanner scanner,
            ProductService productService) {

        System.out.print("Enter Product Name: ");
        String productName = scanner.nextLine();

        List<Product> products = productService.searchByName(productName);

        displayProductsOrMessage(products);
    }

    private static void searchProductByCategory(
            Scanner scanner,
            ProductService productService) {

        System.out.print("Enter Category: ");
        String category = scanner.nextLine();

        List<Product> products = productService.searchByCategory(category);

        displayProductsOrMessage(products);
    }

    private static void showUpdateProductMenu(
            Scanner scanner,
            ProductService productService) {

        while (true) {

            System.out.println("\n========== UPDATE PRODUCT ==========");
            System.out.println("1. Update Price");
            System.out.println("2. Update Quantity");
            System.out.println("3. Back");
            System.out.println("====================================");

            System.out.print("Enter your choice: ");
            int updateChoice = scanner.nextInt();
            scanner.nextLine();

            switch (updateChoice) {

                case 1:
                    updateProductPrice(scanner, productService);
                    break;

                case 2:
                    updateProductQuantity(scanner, productService);
                    break;

                case 3:
                    return;

                default:
                    System.out.println("\nInvalid choice. Please try again.");
            }
        }
    }

    private static void updateProductPrice(
            Scanner scanner,
            ProductService productService) {

        System.out.print("Enter Product ID: ");
        int productId = scanner.nextInt();

        System.out.print("Enter New Price: ");
        double newPrice = scanner.nextDouble();
        scanner.nextLine();

        try {
            productService.updatePrice(productId, newPrice);
            System.out.println("\nProduct price updated successfully.");

        } catch (ProductNotFoundException e) {
            System.out.println("\n" + e.getMessage());
        }
    }

    private static void updateProductQuantity(
            Scanner scanner,
            ProductService productService) {

        System.out.print("Enter Product ID: ");
        int productId = scanner.nextInt();

        System.out.print("Enter New Quantity: ");
        int newQuantity = scanner.nextInt();
        scanner.nextLine();

        try {
            productService.updateQuantity(productId, newQuantity);
            System.out.println("\nProduct quantity updated successfully.");

        } catch (ProductNotFoundException |
                 InvalidQuantityException e) {

            System.out.println("\n" + e.getMessage());
        }
    }

    private static void deleteProduct(
            Scanner scanner,
            ProductService productService) {

        System.out.print("\nEnter Product ID to delete: ");
        int productId = scanner.nextInt();
        scanner.nextLine();

        try {
            productService.deleteProduct(productId);
            System.out.println("\nProduct deleted successfully.");

        } catch (ProductNotFoundException e) {
            System.out.println("\n" + e.getMessage());
        }
    }

    private static void viewAllCustomers(
            CustomerService customerService) {

        List<Customer> customers = customerService.getAllCustomers();

        if (customers.isEmpty()) {
            System.out.println("\nNo customers registered.");
            return;
        }

        System.out.println("\n========== ALL CUSTOMERS ==========");

        for (Customer customer : customers) {
            System.out.println(customer);
        }
    }

    private static void showCustomerManagementMenu(
            Scanner scanner,
            CustomerService customerService) {

        while (true) {

            System.out.println("\n========== CUSTOMER MANAGEMENT ==========");
            System.out.println("1. View Customer Details");
            System.out.println("2. Search Customer by ID");
            System.out.println("3. Update Customer Address");
            System.out.println("4. Back");
            System.out.println("=========================================");

            System.out.print("Enter your choice: ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {

                case 1:
                    viewCustomerDetails(scanner, customerService);
                    break;

                case 2:
                    searchCustomerById(scanner, customerService);
                    break;

                case 3:
                    updateCustomerAddress(scanner, customerService);
                    break;

                case 4:
                    return;

                default:
                    System.out.println("\nInvalid choice. Please try again.");
            }
        }
    }

    private static void viewCustomerDetails(
            Scanner scanner,
            CustomerService customerService) {

        System.out.print("\nEnter Customer ID: ");
        int customerId = scanner.nextInt();
        scanner.nextLine();

        try {
            Customer customer =
                    customerService.getCustomerById(customerId);

            System.out.println(customer);

        } catch (CustomerNotFoundException e) {
            System.out.println("\n" + e.getMessage());
        }
    }

    private static void searchCustomerById(
            Scanner scanner,
            CustomerService customerService) {

        System.out.print("\nEnter Customer ID: ");
        int customerId = scanner.nextInt();
        scanner.nextLine();

        try {
            Customer customer =
                    customerService.getCustomerById(customerId);

            System.out.println("\nCustomer found successfully.");
            System.out.println(customer);

        } catch (CustomerNotFoundException e) {
            System.out.println("\n" + e.getMessage());
        }
    }

    private static void updateCustomerAddress(
            Scanner scanner,
            CustomerService customerService) {

        System.out.print("\nEnter Customer ID: ");
        int customerId = scanner.nextInt();
        scanner.nextLine();

        try {
            Customer customer =
                    customerService.getCustomerById(customerId);

            System.out.println("\nCurrent Address : " + customer.getAddress());
            System.out.print("Enter New Address: ");
            String newAddress = scanner.nextLine();

            customerService.updateAddress(
                    customerId,
                    newAddress
            );

            System.out.println("\nCustomer address updated successfully.");

        } catch (CustomerNotFoundException e) {
            System.out.println("\n" + e.getMessage());
        }
    }

    private static void viewAllOrders(
            OrderService orderService) {

        List<Order> orders = orderService.getAllOrders();

        if (orders.isEmpty()) {
            System.out.println("\nNo orders available.");
            return;
        }

        System.out.println("\n========== ALL ORDERS ==========");

        for (Order order : orders) {
            System.out.println(order);
        }
    }

    private static void updateOrderStatus(
            Scanner scanner,
            OrderService orderService) {

        System.out.println("\n========== UPDATE ORDER STATUS ==========");

        System.out.print("Enter Order ID: ");
        int orderId = scanner.nextInt();

        try {
            Order order = orderService.getOrderById(orderId);

            System.out.println("\nCurrent Status : " + order.getOrderStatus());
            System.out.println("----------------------------------------");

            switch (order.getOrderStatus()) {

                case PLACED:
                    System.out.println("1. CONFIRMED");
                    System.out.println("2. CANCELLED");
                    break;

                case CONFIRMED:
                    System.out.println("1. SHIPPED");
                    System.out.println("2. CANCELLED");
                    break;

                case SHIPPED:
                    System.out.println("1. DELIVERED");
                    break;

                case DELIVERED:
                    System.out.println("Order is already DELIVERED.");
                    return;

                case CANCELLED:
                    System.out.println("Order is already CANCELLED.");
                    return;
            }

            System.out.print("\nEnter new status: ");
            int statusChoice = scanner.nextInt();

            OrderStatus newStatus;

            switch (order.getOrderStatus()) {

                case PLACED:
                    newStatus = switch (statusChoice) {
                        case 1 -> OrderStatus.CONFIRMED;
                        case 2 -> OrderStatus.CANCELLED;
                        default -> null;
                    };
                    break;

                case CONFIRMED:
                    newStatus = switch (statusChoice) {
                        case 1 -> OrderStatus.SHIPPED;
                        case 2 -> OrderStatus.CANCELLED;
                        default -> null;
                    };
                    break;

                case SHIPPED:
                    newStatus = statusChoice == 1
                            ? OrderStatus.DELIVERED
                            : null;
                    break;

                default:
                    newStatus = null;
            }

            if (newStatus == null) {
                System.out.println("\nInvalid status choice.");
                return;
            }

            orderService.updateOrderStatus(orderId, newStatus);

            System.out.println("\nOrder status updated successfully.");
            System.out.println("Order ID     : " + orderId);
            System.out.println("Order Status : " + newStatus);

        } catch (InvalidOrderException e) {
            System.out.println("\n" + e.getMessage());
        }
    }

    // ============================================================
    // CUSTOMER MENU
    // ============================================================

    private static void showCustomerMenu(
            Scanner scanner,
            ProductService productService,
            CustomerService customerService,
            CartService cartService,
            OrderService orderService) {

        Integer loggedInCustomerId = null;

        while (true) {

            System.out.println("\n========================================");
            System.out.println("             CUSTOMER MENU");
            System.out.println("========================================");

            if (loggedInCustomerId == null) {

                System.out.println("Status: Not Logged In");
                System.out.println("----------------------------------------");
                System.out.println("1. Register");
                System.out.println("2. Login");
                System.out.println("3. View Products");
                System.out.println("4. Search Product");
                System.out.println("5. Add Product to Cart");
                System.out.println("6. View Cart");
                System.out.println("7. Increase Product Quantity");
                System.out.println("8. Decrease Product Quantity");
                System.out.println("9. Remove Product from Cart");
                System.out.println("10. Clear Cart");
                System.out.println("11. Place Order");
                System.out.println("12. Exit");
                System.out.println("========================================");

                System.out.print("Enter your choice: ");
                int choice = scanner.nextInt();

                switch (choice) {

                    case 1:
                        registerCustomer(scanner, customerService);
                        break;

                    case 2:
                        loggedInCustomerId =
                                loginCustomer(
                                        scanner,
                                        customerService,
                                        cartService,
                                        loggedInCustomerId
                                );
                        break;

                    case 3:
                        viewAllProducts(productService);
                        break;

                    case 4:
                        showCustomerProductSearchMenu(
                                scanner,
                                productService
                        );
                        break;

                    case 5:
                        addProductToCart(
                                scanner,
                                GUEST_CART_ID,
                                cartService
                        );
                        break;

                    case 6:
                        viewCart(
                                GUEST_CART_ID,
                                cartService
                        );
                        break;

                    case 7:
                        increaseCartQuantity(
                                scanner,
                                GUEST_CART_ID,
                                cartService
                        );
                        break;

                    case 8:
                        decreaseCartQuantity(
                                scanner,
                                GUEST_CART_ID,
                                cartService
                        );
                        break;

                    case 9:
                        removeProductFromCart(
                                scanner,
                                GUEST_CART_ID,
                                cartService
                        );
                        break;

                    case 10:
                        clearCart(
                                GUEST_CART_ID,
                                cartService
                        );
                        break;

                    case 11:
                        showLoginRequiredMessage();
                        break;

                    case 12:
                        return;

                    default:
                        System.out.println(
                                "\nInvalid choice. Please try again."
                        );
                }

            } else {

                Customer customer =
                        customerService.getCustomerById(loggedInCustomerId);

                System.out.println(
                        "Logged In: " + customer.getName()
                                + " (ID: " + loggedInCustomerId + ")"
                );

                System.out.println("----------------------------------------");
                System.out.println("1. View Products");
                System.out.println("2. Search Product");
                System.out.println("3. Add Product to Cart");
                System.out.println("4. View Cart");
                System.out.println("5. Increase Product Quantity");
                System.out.println("6. Decrease Product Quantity");
                System.out.println("7. Remove Product from Cart");
                System.out.println("8. Clear Cart");
                System.out.println("9. Place Order");
                System.out.println("10. View My Orders");
                System.out.println("11. Cancel Order");
                System.out.println("12. Logout");
                System.out.println("========================================");

                System.out.print("Enter your choice: ");
                int choice = scanner.nextInt();

                switch (choice) {

                    case 1:
                        viewAllProducts(productService);
                        break;

                    case 2:
                        showCustomerProductSearchMenu(
                                scanner,
                                productService
                        );
                        break;

                    case 3:
                        addProductToCart(
                                scanner,
                                loggedInCustomerId,
                                cartService
                        );
                        break;

                    case 4:
                        viewCart(loggedInCustomerId, cartService);
                        break;

                    case 5:
                        increaseCartQuantity(
                                scanner,
                                loggedInCustomerId,
                                cartService
                        );
                        break;

                    case 6:
                        decreaseCartQuantity(
                                scanner,
                                loggedInCustomerId,
                                cartService
                        );
                        break;

                    case 7:
                        removeProductFromCart(
                                scanner,
                                loggedInCustomerId,
                                cartService
                        );
                        break;

                    case 8:
                        clearCart(loggedInCustomerId, cartService);
                        break;

                    case 9:
                        placeOrder(
                                loggedInCustomerId,
                                customerService,
                                orderService
                        );
                        break;

                    case 10:
                        viewMyOrders(
                                loggedInCustomerId,
                                customerService,
                                orderService
                        );
                        break;

                    case 11:
                        cancelOrder(
                                scanner,
                                loggedInCustomerId,
                                customerService,
                                orderService
                        );
                        break;

                    case 12:
                        System.out.println("\nLogged out successfully.");
                        loggedInCustomerId = null;
                        break;

                    default:
                        System.out.println(
                                "\nInvalid choice. Please try again."
                        );
                }
            }
        }
    }

    private static void registerCustomer(
            Scanner scanner,
            CustomerService customerService) {

        System.out.println("\n========== CUSTOMER REGISTRATION ==========");
        scanner.nextLine();

        System.out.print("Enter Name: ");
        String name = scanner.nextLine();

        System.out.print("Enter Email: ");
        String email = scanner.nextLine();

        System.out.print("Enter Mobile: ");
        String mobile = scanner.nextLine();

        System.out.print("Enter Address: ");
        String address = scanner.nextLine();

        Customer customer = new Customer(
                0,
                name,
                email,
                mobile,
                address
        );

        Customer savedCustomer =
                customerService.registerCustomer(customer);

        System.out.println("\nCustomer registered successfully.");
        System.out.println(
                "Generated Customer ID : "
                        + savedCustomer.getCustomerId()
        );
    }

    private static Integer loginCustomer(
            Scanner scanner,
            CustomerService customerService,
            CartService cartService,
            Integer currentCustomerId) {

        System.out.print("\nEnter Customer ID: ");
        int customerId = scanner.nextInt();

        try {
            Customer customer =
                    customerService.getCustomerById(customerId);

            // Move guest cart to the logged-in customer's cart.
            cartService.mergeCart(
                    GUEST_CART_ID,
                    customer.getCustomerId()
            );

            System.out.println(
                    "\nLogin successful. Welcome, "
                            + customer.getName() + "!"
            );

            return customer.getCustomerId();

        } catch (CustomerNotFoundException e) {
            System.out.println("\n" + e.getMessage());
            return currentCustomerId;
        }
    }

    private static void showCustomerProductSearchMenu(
            Scanner scanner,
            ProductService productService) {

        while (true) {

            System.out.println("\n========== SEARCH PRODUCT ==========");
            System.out.println("1. Search by Name");
            System.out.println("2. Search by Category");
            System.out.println("3. Search by Brand");
            System.out.println("4. Search by Price Range");
            System.out.println("5. Back");
            System.out.println("====================================");

            System.out.print("Enter your choice: ");
            int searchChoice = scanner.nextInt();
            scanner.nextLine();

            switch (searchChoice) {

                case 1:
                    searchProductByName(scanner, productService);
                    break;

                case 2:
                    searchProductByCategory(scanner, productService);
                    break;

                case 3:
                    searchProductByBrand(scanner, productService);
                    break;

                case 4:
                    searchProductByPriceRange(scanner, productService);
                    break;

                case 5:
                    return;

                default:
                    System.out.println("\nInvalid choice. Please try again.");
            }
        }
    }

    private static void searchProductByBrand(
            Scanner scanner,
            ProductService productService) {

        System.out.print("Enter Brand: ");
        String brand = scanner.nextLine();

        List<Product> products =
                productService.searchByBrand(brand);

        displayProductsOrMessage(products);
    }

    private static void searchProductByPriceRange(
            Scanner scanner,
            ProductService productService) {

        System.out.print("Enter Minimum Price: ");
        double minPrice = scanner.nextDouble();

        System.out.print("Enter Maximum Price: ");
        double maxPrice = scanner.nextDouble();
        scanner.nextLine();

        List<Product> products =
                productService.searchByPriceRange(minPrice, maxPrice);

        displayProductsOrMessage(products);
    }

    private static void displayProductsOrMessage(
            List<Product> products) {

        if (products.isEmpty()) {
            System.out.println("\nNo products found.");
            return;
        }

        for (Product product : products) {
            System.out.println(product);
        }
    }

    private static void addProductToCart(
            Scanner scanner,
            int cartOwnerId,
            CartService cartService) {

        System.out.print("\nEnter Product ID: ");
        int productId = scanner.nextInt();

        System.out.print("Enter Quantity: ");
        int quantity = scanner.nextInt();

        try {
            cartService.addToCart(
                    cartOwnerId,
                    productId,
                    quantity
            );

            System.out.println(
                    "\nProduct added to cart successfully."
            );

        } catch (ProductNotFoundException |
                 InvalidQuantityException |
                 InsufficientStockException e) {

            System.out.println("\n" + e.getMessage());
        }
    }

    private static void viewCart(
            int customerId,
            CartService cartService) {

        List<CartItem> cartItems =
                cartService.viewCart(customerId);

        if (cartItems.isEmpty()) {
            System.out.println("\nCart is empty.");
            return;
        }

        System.out.println("\n========== YOUR CART ==========");

        for (CartItem item : cartItems) {
            System.out.println(item);
        }

        double total =
                cartService.calculateCartTotal(customerId);

        System.out.println("--------------------------------");
        System.out.printf("Cart Total : ₹%.2f%n", total);
        System.out.println("================================");
    }

    private static void removeProductFromCart(
            Scanner scanner,
            int customerId,
            CartService cartService) {

        System.out.print("\nEnter Product ID: ");
        int productId = scanner.nextInt();

        cartService.removeFromCart(
                customerId,
                productId
        );

        System.out.println(
                "\nProduct removed from cart successfully."
        );
    }

    private static void increaseCartQuantity(
            Scanner scanner,
            int customerId,
            CartService cartService) {

        System.out.print("\nEnter Product ID: ");
        int productId = scanner.nextInt();

        try {
            cartService.increaseQuantity(customerId, productId);
            System.out.println("\nProduct quantity increased successfully.");

        } catch (ProductNotFoundException |
                 InsufficientStockException e) {

            System.out.println("\n" + e.getMessage());
        }
    }

    private static void decreaseCartQuantity(
            Scanner scanner,
            int customerId,
            CartService cartService) {

        System.out.print("\nEnter Product ID: ");
        int productId = scanner.nextInt();

        try {
            cartService.decreaseQuantity(customerId, productId);
            System.out.println("\nProduct quantity decreased successfully.");

        } catch (ProductNotFoundException e) {
            System.out.println("\n" + e.getMessage());
        }
    }

    private static void clearCart(
            int customerId,
            CartService cartService) {

        List<CartItem> cartItems = cartService.viewCart(customerId);

        if (cartItems.isEmpty()) {
            System.out.println("\nCart is already empty.");
            return;
        }

        cartService.clearCart(customerId);
        System.out.println("\nCart cleared successfully.");
    }

    private static void placeOrder(
            int customerId,
            CustomerService customerService,
            OrderService orderService) {

        try {
            customerService.getCustomerById(customerId);

            Order order =
                    orderService.placeOrder(customerId);

            System.out.println("\n========== ORDER PLACED ==========");
            System.out.println("Order ID     : " + order.getOrderId());
            System.out.println("Customer ID  : " + order.getCustomerId());
            System.out.printf(
                    "Total Amount : ₹%.2f%n",
                    order.getTotalAmount()
            );
            System.out.println("Order Status : " + order.getOrderStatus());
            System.out.println("Order Date   : " + order.getOrderDate());
            System.out.println("==================================");

        } catch (CustomerNotFoundException |
                 InvalidOrderException |
                 ProductNotFoundException |
                 InsufficientStockException e) {

            System.out.println("\n" + e.getMessage());
        }
    }

    private static void viewMyOrders(
            int customerId,
            CustomerService customerService,
            OrderService orderService) {

        try {
            customerService.getCustomerById(customerId);

            List<Order> orders =
                    orderService.getOrdersByCustomer(customerId);

            if (orders.isEmpty()) {
                System.out.println("\nNo orders found.");
                return;
            }

            System.out.println("\n========== MY ORDERS ==========");

            for (Order order : orders) {
                System.out.println(
                        "Order ID     : " + order.getOrderId()
                );
                System.out.println(
                        "Order Date   : " + order.getOrderDate()
                );
                System.out.printf(
                        "Total Amount : ₹%.2f%n",
                        order.getTotalAmount()
                );
                System.out.println(
                        "Order Status : " + order.getOrderStatus()
                );
                System.out.println("--------------------------------");
            }

        } catch (CustomerNotFoundException e) {
            System.out.println("\n" + e.getMessage());
        }
    }

    private static void cancelOrder(
            Scanner scanner,
            int customerId,
            CustomerService customerService,
            OrderService orderService) {

        System.out.print("\nEnter Order ID: ");
        int orderId = scanner.nextInt();

        try {
            customerService.getCustomerById(customerId);

            Order order =
                    orderService.getOrderById(orderId);

            if (order.getCustomerId() != customerId) {
                System.out.println(
                        "\nYou cannot cancel another customer's order."
                );
                return;
            }

            orderService.cancelOrder(orderId);

            System.out.println(
                    "\nOrder " + orderId
                            + " cancelled successfully."
            );

        } catch (CustomerNotFoundException |
                 InvalidOrderException e) {

            System.out.println("\n" + e.getMessage());
        }
    }

    private static void showLoginRequiredMessage() {
        System.out.println(
                "\nPlease login first to perform this operation."
        );
    }
}
