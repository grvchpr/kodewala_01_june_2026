
package com.ecommerce;

import java.sql.SQLException;
import java.util.List;

import com.ecommerce.entity.CartItems;
import com.ecommerce.entity.Orders;
import com.ecommerce.entity.Products;
import com.ecommerce.service.OrderService;
import com.ecommerce.service.ProductService;
import com.ecommerce.util.ConsoleOrderReceipt;

public class OrderReceiptTest {

    public static void main(String[] args) {

        OrderService orderService = new OrderService();
        ProductService productService = new ProductService();

        int orderId = 2;

        try {
            Orders order = orderService.getOrderById(orderId);

            List<CartItems> items =
                    orderService.getOrderItems(orderId);

            if (items.isEmpty()) {
                System.out.println("No items found for order #" + orderId);
                return;
            }

            int stockAfter = 0;

            for (CartItems item : items) {
                Products product =
                        productService.getProductById(item.getProductId());

                stockAfter = product.getQuantity();

                ConsoleOrderReceipt.print(
                        order.getOrderId(),
                        order.getCustomerId(),
                        product.getProductName(),
                        item.getQuantity(),
                        item.getPrice(),
                        item.getSubtotal(),
                        order.getOrderStatus(),
                        stockAfter + item.getQuantity(),
                        stockAfter,
                        true
                );
            }

        } catch (SQLException e) {
            System.err.println(
                    "Unable to display receipt: " + e.getMessage());
            e.printStackTrace();
        } catch (RuntimeException e) {
            System.err.println(
                    "Receipt error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
