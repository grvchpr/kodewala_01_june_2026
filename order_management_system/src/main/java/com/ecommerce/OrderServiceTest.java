
package com.ecommerce;

import com.ecommerce.entity.Orders;
import com.ecommerce.service.CartService;
import com.ecommerce.service.OrderService;
import com.ecommerce.service.ProductService;

public class OrderServiceTest {

    public static void main(String[] args) {

        OrderService orderService = new OrderService();
        ProductService productService = new ProductService();
        CartService cartService = new CartService();

        int customerId = 1;

        try {
            System.out.println("Cart before checkout:");

            cartService.getCart(customerId)
                    .forEach(System.out::println);

            Orders order = orderService.placeOrder(customerId);

            System.out.println("\nOrder placed successfully!");
            System.out.println("Generated Order ID: "
                    + order.getOrderId());
            System.out.println("Order: " + order);


System.out.println("\nOrder items:");

orderService.getOrderItems(order.getOrderId())
        .forEach(item -> {
            try {
                var product = orderService.getProductForOrderItem(
                        item.getProductId());

                System.out.println("Product: " + product.getProductName());
                System.out.println("Quantity: " + item.getQuantity());
                System.out.println("Unit price: ₹" + item.getPrice());
                System.out.println("Subtotal: ₹" + item.getSubtotal());
                System.out.println("----------------------------------------");

            } catch (java.sql.SQLException e) {
                throw new RuntimeException(e);
            }
        });


            System.out.println("\nProduct stock after checkout:");

            productService.getAllProducts()
                    .forEach(System.out::println);

            System.out.println("\nCart after checkout:");

            cartService.getCart(customerId)
                    .forEach(System.out::println);

        } catch (Exception e) {
            System.err.println("Order test failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
