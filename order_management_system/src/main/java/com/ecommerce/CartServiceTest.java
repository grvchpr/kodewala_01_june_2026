
package com.ecommerce;

import java.math.BigDecimal;
import java.util.List;

import com.ecommerce.dao.ProductDAO;
import com.ecommerce.entity.Cart;
import com.ecommerce.entity.Products;
import com.ecommerce.service.CartService;
import com.ecommerce.util.ConsoleUI;

public class CartServiceTest {

    public static void main(String[] args) {

        CartService cartService = new CartService();
        ProductDAO productDAO = new ProductDAO();

        int customerId = 1;

        try {
            List<Cart> cartItems = cartService.getCart(customerId);

            ConsoleUI.header("Shopping Cart");
            ConsoleUI.field("Customer ID", customerId);

            if (cartItems.isEmpty()) {
                ConsoleUI.info("Your cart is empty.");
                ConsoleUI.success("Cart retrieved successfully");
                return;
            }

            BigDecimal total = BigDecimal.ZERO;

            for (Cart item : cartItems) {
                Products product =
                        productDAO.findById(item.getProductId());

                if (product == null) {
                    ConsoleUI.error(
                            "Product not found: " + item.getProductId());
                    continue;
                }

                BigDecimal subtotal = product.getPrice()
                        .multiply(BigDecimal.valueOf(item.getQuantity()));

                total = total.add(subtotal);

                ConsoleUI.section("Cart Item");
                ConsoleUI.field("Cart ID", item.getCartId());
                ConsoleUI.field("Product ID", item.getProductId());
                ConsoleUI.field("Product Name", product.getProductName());
                ConsoleUI.field("Brand", product.getBrand());
                ConsoleUI.field("Quantity", item.getQuantity());
                ConsoleUI.field("Unit Price", "₹" + product.getPrice());
                ConsoleUI.field("Subtotal", "₹" + subtotal);
            }

            ConsoleUI.section("Cart Summary");
            ConsoleUI.field("Total", "₹" + total);
            ConsoleUI.success("Cart retrieved successfully");

        } catch (Exception e) {
            ConsoleUI.error(e.getMessage());
        }
    }
}
