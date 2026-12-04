package com.kodewala.ecommerce.repository;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.kodewala.ecommerce.model.Product;

public class ProductRepository {

    private final List<Product> products = new ArrayList<>();
    private final Set<Integer> productIds = new HashSet<>();
    private int nextProductId = 1001;

    // Save product and generate Product ID automatically
    public Product save(Product product) {

        int productId = nextProductId++;

        product.setProductId(productId);
        productIds.add(productId);
        products.add(product);

        return product;
    }

    // Check whether product ID already exists
    public boolean existsById(int productId) {
        return productIds.contains(productId);
    }

    // Find all products
    public List<Product> findAll() {
        return new ArrayList<>(products);
    }

    // Find product by ID
    public Product findById(int productId) {

        for (Product product : products) {

            if (product.getProductId() == productId) {
                return product;
            }
        }

        return null;
    }

    // Delete product by ID
    public boolean delete(int productId) {

        boolean removed = products.removeIf(
                product -> product.getProductId() == productId
        );

        if (removed) {
            productIds.remove(productId);
        }

        return removed;
    }
}
