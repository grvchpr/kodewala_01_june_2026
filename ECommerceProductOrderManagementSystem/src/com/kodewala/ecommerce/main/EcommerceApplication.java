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
import com.kodewala.ecommerce.model.Product;
import com.kodewala.ecommerce.repository.CustomerRepository;
import com.kodewala.ecommerce.repository.OrderRepository;
import com.kodewala.ecommerce.repository.ProductRepository;
import com.kodewala.ecommerce.service.CartService;
import com.kodewala.ecommerce.service.CustomerService;
import com.kodewala.ecommerce.service.OrderService;
import com.kodewala.ecommerce.service.ProductService;

public class EcommerceApplication {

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

		OrderService orderService = new OrderService(orderRepository, productRepository, cartService);

		// Main loop
		while (true) {

			System.out.println("\n===== E-COMMERCE SYSTEM =====");
			System.out.println("1. Admin");
			System.out.println("2. Customer");
			System.out.println("3. Exit");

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
				System.out.println("Thank you for using E-Commerce System.");
				scanner.close();
				return;

			default:
				System.out.println("Invalid choice.");
			}
		}
	}

	// Admin menu
	private static void showAdminMenu(Scanner scanner, ProductService productService, CustomerService customerService,
			OrderService orderService) {

		while (true) {

			System.out.println("\n===== ADMIN MENU =====");
			System.out.println("1. Add Product");
			System.out.println("2. View Products");
			System.out.println("3. Search Product");
			System.out.println("4. Update Product");
			System.out.println("5. Delete Product");
			System.out.println("6. View Customers");
			System.out.println("7. View All Orders");
			System.out.println("8. Exit");

			System.out.print("Enter your choice: ");
			int choice = scanner.nextInt();

			switch (choice) {

			case 1:

			    System.out.print("Enter Product ID: ");
			    int productId = scanner.nextInt();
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
			            productId,
			            productName,
			            category,
			            price,
			            quantity,
			            brand
			    );

			    productService.addProduct(product);

			    System.out.println("Product added successfully.");

			    break;

			case 2:

			    List<Product> products = productService.getAllProducts();

			    if (products.isEmpty()) {
			        System.out.println("No products available.");
			    } else {
			        System.out.println("\n===== ALL PRODUCTS =====");

			        for (Product p : products) {
			            System.out.println(p);
			        }
			    }

			    break;

			case 3:

			    while (true) {

			        System.out.println("\n===== SEARCH PRODUCT =====");
			        System.out.println("1. Search by ID");
			        System.out.println("2. Search by Name");
			        System.out.println("3. Search by Category");
			        System.out.println("4. Back");

			        System.out.print("Enter your choice: ");
			        int searchChoice = scanner.nextInt();
			        scanner.nextLine();

			        switch (searchChoice) {

			            case 1:

			                System.out.print("Enter Product ID: ");
			                int searchId = scanner.nextInt();
			                scanner.nextLine();

			                try {
			                    Product p =
			                            productService.getProductById(searchId);

			                    System.out.println(p);

			                } catch (ProductNotFoundException e) {
			                    System.out.println(e.getMessage());
			                }

			                break;

			            case 2:

			                System.out.print("Enter Product Name: ");
			                String searchName = scanner.nextLine();

			                List<Product> nameResults =
			                        productService.searchByName(searchName);

			                if (nameResults.isEmpty()) {
			                    System.out.println("No products found.");
			                } else {
			                    nameResults.forEach(System.out::println);
			                }

			                break;

			            case 3:

			                System.out.print("Enter Category: ");
			                String searchCategory = scanner.nextLine();

			                List<Product> categoryResults =
			                        productService.searchByCategory(searchCategory);

			                if (categoryResults.isEmpty()) {
			                    System.out.println("No products found.");
			                } else {
			                    categoryResults.forEach(System.out::println);
			                }

			                break;

			            case 4:
			                break;

			            default:
			                System.out.println("Invalid choice.");
			        }

			        if (searchChoice == 4) {
			            break;
			        }
			    }

			    break;

			case 4:

			    while (true) {

			        System.out.println("\n===== UPDATE PRODUCT =====");
			        System.out.println("1. Update Price");
			        System.out.println("2. Update Quantity");
			        System.out.println("3. Back");

			        System.out.print("Enter your choice: ");
			        int updateChoice = scanner.nextInt();
			        scanner.nextLine();

			        switch (updateChoice) {

			            case 1:

			                System.out.print("Enter Product ID: ");
			                int priceProductId = scanner.nextInt();

			                System.out.print("Enter New Price: ");
			                double newPrice = scanner.nextDouble();
			                scanner.nextLine();

			                try {
			                    productService.updatePrice(
			                            priceProductId,
			                            newPrice
			                    );

			                    System.out.println(
			                            "Product price updated successfully."
			                    );

			                } catch (ProductNotFoundException e) {
			                    System.out.println(e.getMessage());
			                }

			                break;

			            case 2:

			                System.out.print("Enter Product ID: ");
			                int quantityProductId = scanner.nextInt();

			                System.out.print("Enter New Quantity: ");
			                int newQuantity = scanner.nextInt();
			                scanner.nextLine();

			                try {
			                    productService.updateQuantity(
			                            quantityProductId,
			                            newQuantity
			                    );

			                    System.out.println(
			                            "Product quantity updated successfully."
			                    );

			                } catch (ProductNotFoundException
			                        | InvalidQuantityException e) {

			                    System.out.println(e.getMessage());
			                }

			                break;

			            case 3:
			                break;

			            default:
			                System.out.println("Invalid choice.");
			        }

			        if (updateChoice == 3) {
			            break;
			        }
			    }

			    break;

			case 5:

			    System.out.print("Enter Product ID to delete: ");
			    int deleteProductId = scanner.nextInt();
			    scanner.nextLine();

			    try {
			        productService.deleteProduct(deleteProductId);

			        System.out.println(
			                "Product deleted successfully."
			        );

			    } catch (ProductNotFoundException e) {
			        System.out.println(e.getMessage());
			    }

			    break;

			case 6:

			    List<Customer> customers =
			            customerService.getAllCustomers();

			    if (customers.isEmpty()) {
			        System.out.println("No customers registered.");
			    } else {
			        System.out.println("\n===== ALL CUSTOMERS =====");

			        for (Customer customer : customers) {
			            System.out.println(customer);
			        }
			    }

			    break;

			case 7:

			    List<Order> orders = orderService.getAllOrders();

			    if (orders.isEmpty()) {
			        System.out.println("No orders available.");
			    } else {
			        System.out.println("\n===== ALL ORDERS =====");

			        for (Order order : orders) {
			            System.out.println(order);
			        }
			    }

			    break;

			case 8:
				return;

			default:
				System.out.println("Invalid choice.");
			}
		}
	}
	
	// Customer menu
	private static void showCustomerMenu(
	        Scanner scanner,
	        ProductService productService,
	        CustomerService customerService,
	        CartService cartService,
	        OrderService orderService) {

	    while (true) {

	        System.out.println("\n===== CUSTOMER MENU =====");
	        System.out.println("1. Register");
	        System.out.println("2. Login");
	        System.out.println("3. View Products");
	        System.out.println("4. Search Product");
	        System.out.println("5. Add Product to Cart");
	        System.out.println("6. View Cart");
	        System.out.println("7. Remove Product from Cart");
	        System.out.println("8. Place Order");
	        System.out.println("9. View My Orders");
	        System.out.println("10. Cancel Order");
	        System.out.println("11. Logout");

	        System.out.print("Enter your choice: ");
	        int choice = scanner.nextInt();

	        switch (choice) {

	            case 1:
	                System.out.print("Enter Customer ID: ");
	                int customerId = scanner.nextInt();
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
	                    customerId,
	                    name,
	                    email,
	                    mobile,
	                    address
	                );

	                customerService.registerCustomer(customer);

	                System.out.println("Customer registered successfully.");
	                break;

	            case 2:
	                System.out.print("Enter Customer ID: ");
	                int loginCustomerId = scanner.nextInt();

	                try {
	                    Customer loggedInCustomer =
	                        customerService.getCustomerById(loginCustomerId);

	                    System.out.println(
	                        "Login successful. Welcome, "
	                        + loggedInCustomer.getName() + "!"
	                    );

	                } catch (CustomerNotFoundException e) {
	                    System.out.println(e.getMessage());
	                }
	                break;

	            case 3:
	                List<Product> products = productService.getAllProducts();

	                if (products.isEmpty()) {
	                    System.out.println("No products available.");
	                } else {
	                    System.out.println("\n===== AVAILABLE PRODUCTS =====");

	                    for (Product product : products) {
	                        System.out.println(product);
	                    }
	                }
	                break;

	            case 4:
	                while (true) {

	                    System.out.println("\n===== SEARCH PRODUCT =====");
	                    System.out.println("1. Search by Name");
	                    System.out.println("2. Search by Category");
	                    System.out.println("3. Search by Brand");
	                    System.out.println("4. Search by Price Range");
	                    System.out.println("5. Back");

	                    System.out.print("Enter your choice: ");
	                    int searchChoice = scanner.nextInt();
	                    scanner.nextLine();

	                    switch (searchChoice) {

	                        case 1:
	                            System.out.print("Enter Product Name: ");
	                            String searchName = scanner.nextLine();

	                            List<Product> nameResults =
	                                productService.searchByName(searchName);

	                            if (nameResults.isEmpty()) {
	                                System.out.println("No products found.");
	                            } else {
	                                nameResults.forEach(System.out::println);
	                            }
	                            break;

	                        case 2:
	                            System.out.print("Enter Category: ");
	                            String searchCategory = scanner.nextLine();

	                            List<Product> categoryResults =
	                                productService.searchByCategory(searchCategory);

	                            if (categoryResults.isEmpty()) {
	                                System.out.println("No products found.");
	                            } else {
	                                categoryResults.forEach(System.out::println);
	                            }
	                            break;

	                        case 3:
	                            System.out.print("Enter Brand: ");
	                            String searchBrand = scanner.nextLine();

	                            List<Product> brandResults =
	                                productService.searchByBrand(searchBrand);

	                            if (brandResults.isEmpty()) {
	                                System.out.println("No products found.");
	                            } else {
	                                brandResults.forEach(System.out::println);
	                            }
	                            break;

	                        case 4:
	                            System.out.print("Enter Minimum Price: ");
	                            double minPrice = scanner.nextDouble();

	                            System.out.print("Enter Maximum Price: ");
	                            double maxPrice = scanner.nextDouble();

	                            List<Product> priceResults =
	                                productService.searchByPriceRange(minPrice, maxPrice);

	                            if (priceResults.isEmpty()) {
	                                System.out.println("No products found.");
	                            } else {
	                                priceResults.forEach(System.out::println);
	                            }
	                            break;

	                        case 5:
	                            break;

	                        default:
	                            System.out.println("Invalid choice.");
	                    }

	                    if (searchChoice == 5) {
	                        break;
	                    }
	                }
	                break;

	            case 5:
	                System.out.print("Enter Product ID: ");
	                int productId = scanner.nextInt();

	                System.out.print("Enter Quantity: ");
	                int quantity = scanner.nextInt();

	                System.out.print("Enter Customer ID: ");
	                int cartCustomerId = scanner.nextInt();

	                try {
	                    customerService.getCustomerById(cartCustomerId);

	                    cartService.addToCart(
	                        cartCustomerId,
	                        productId,
	                        quantity
	                    );

	                    System.out.println("Product added to cart successfully.");

	                } catch (CustomerNotFoundException |
	                         ProductNotFoundException |
	                         InvalidQuantityException |
	                         InsufficientStockException e) {

	                    System.out.println(e.getMessage());
	                }
	                break;

	            case 6:
	                System.out.print("Enter Customer ID: ");
	                int viewCartCustomerId = scanner.nextInt();

	                try {
	                    customerService.getCustomerById(viewCartCustomerId);

	                    List<CartItem> cartItems =
	                        cartService.viewCart(viewCartCustomerId);

	                    if (cartItems.isEmpty()) {
	                        System.out.println("Cart is empty.");
	                    } else {
	                        System.out.println("\n===== YOUR CART =====");

	                        for (CartItem item : cartItems) {
	                            System.out.println(item);
	                        }

	                        double total =
	                            cartService.calculateCartTotal(viewCartCustomerId);

	                        System.out.println("----------------------------");
	                        System.out.println("Cart Total: " + total);
	                    }

	                } catch (CustomerNotFoundException e) {
	                    System.out.println(e.getMessage());
	                }
	                break;

	            case 7:
	                System.out.print("Enter Customer ID: ");
	                int removeCustomerId = scanner.nextInt();

	                System.out.print("Enter Product ID: ");
	                int removeProductId = scanner.nextInt();

	                try {
	                    customerService.getCustomerById(removeCustomerId);

	                    cartService.removeFromCart(
	                        removeCustomerId,
	                        removeProductId
	                    );

	                    System.out.println("Product removed from cart successfully.");

	                } catch (CustomerNotFoundException e) {
	                    System.out.println(e.getMessage());
	                }
	                break;

	            case 8:
	                System.out.print("Enter Customer ID: ");
	                int orderCustomerId = scanner.nextInt();

	                try {
	                    customerService.getCustomerById(orderCustomerId);

	                    Order order = orderService.placeOrder(orderCustomerId);

	                    System.out.println("\n===== ORDER PLACED =====");
	                    System.out.println("Order ID: " + order.getOrderId());
	                    System.out.println("Customer ID: " + order.getCustomerId());
	                    System.out.println("Total Amount: " + order.getTotalAmount());
	                    System.out.println("Order Status: " + order.getOrderStatus());
	                    System.out.println("Order Date: " + order.getOrderDate());

	                } catch (CustomerNotFoundException |
	                         InvalidOrderException |
	                         ProductNotFoundException |
	                         InsufficientStockException e) {

	                    System.out.println(e.getMessage());
	                }
	                break;

	            case 9:
	                System.out.print("Enter Customer ID: ");
	                int myOrdersCustomerId = scanner.nextInt();

	                try {
	                    customerService.getCustomerById(myOrdersCustomerId);

	                    List<Order> myOrders =
	                        orderService.getOrdersByCustomer(myOrdersCustomerId);

	                    if (myOrders.isEmpty()) {
	                        System.out.println("No orders found.");
	                    } else {
	                        System.out.println("\n===== MY ORDERS =====");

	                        for (Order order : myOrders) {
	                            System.out.println("Order ID: " + order.getOrderId());
	                            System.out.println("Order Date: " + order.getOrderDate());
	                            System.out.println("Total Amount: " + order.getTotalAmount());
	                            System.out.println("Order Status: " + order.getOrderStatus());
	                            System.out.println("----------------------------");
	                        }
	                    }

	                } catch (CustomerNotFoundException e) {
	                    System.out.println(e.getMessage());
	                }
	                break;

	            case 10:
	                System.out.print("Enter Customer ID: ");
	                int cancelCustomerId = scanner.nextInt();

	                System.out.print("Enter Order ID: ");
	                int cancelOrderId = scanner.nextInt();

	                try {
	                    customerService.getCustomerById(cancelCustomerId);

	                    Order order = orderService.getOrderById(cancelOrderId);

	                    if (order.getCustomerId() != cancelCustomerId) {
	                        System.out.println(
	                            "You cannot cancel another customer's order."
	                        );
	                        break;
	                    }

	                    orderService.cancelOrder(cancelOrderId);

	                    System.out.println(
	                        "Order " + cancelOrderId + " cancelled successfully."
	                    );

	                } catch (CustomerNotFoundException |
	                         InvalidOrderException e) {

	                    System.out.println(e.getMessage());
	                }
	                break;

	            case 11:
	                System.out.println("Logged out.");
	                return;

	            default:
	                System.out.println("Invalid choice.");
	        }
	    }
	}
}