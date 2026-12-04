
package com.ecommerce;

import java.math.BigDecimal;

import com.ecommerce.entity.Products;
import com.ecommerce.service.ProductService;
import com.ecommerce.util.ConsoleUI;

public class ProductServiceTest {

    public static void main(String[] args) {

        ProductService productService = new ProductService();

        try {
            Products product = new Products();
            product.setProductName("USB Keyboard");
            product.setCategory("Electronics");
            product.setPrice(new BigDecimal("1299.00"));
            product.setQuantity(25);
            product.setBrand("Logitech");

            Products savedProduct =
                    productService.addProduct(product);

            ConsoleUI.header("Product Added Successfully");
            ConsoleUI.field("Product ID", savedProduct.getProductId());
            ConsoleUI.field("Product Name", savedProduct.getProductName());
            ConsoleUI.field("Category", savedProduct.getCategory());
            ConsoleUI.field("Brand", savedProduct.getBrand());
            ConsoleUI.field("Price", "₹" + savedProduct.getPrice());
            ConsoleUI.field("Stock", savedProduct.getQuantity());
            ConsoleUI.success("Product saved to database");

            Products foundProduct =
                    productService.getProductById(
                            savedProduct.getProductId());

            ConsoleUI.header("Product Details");
            ConsoleUI.field("Product ID", foundProduct.getProductId());
            ConsoleUI.field("Product Name", foundProduct.getProductName());
            ConsoleUI.field("Category", foundProduct.getCategory());
            ConsoleUI.field("Brand", foundProduct.getBrand());
            ConsoleUI.field("Price", "₹" + foundProduct.getPrice());
            ConsoleUI.field("Stock", foundProduct.getQuantity());
            ConsoleUI.success("Product retrieved successfully");

        } catch (Exception e) {
            ConsoleUI.error(e.getMessage());
        }
    }
}
