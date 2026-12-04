package com.kodewala.ecommerce.service;

import java.util.List;

import com.kodewala.ecommerce.exception.InvalidQuantityException;
import com.kodewala.ecommerce.exception.ProductNotFoundException;
import com.kodewala.ecommerce.model.Product;
import com.kodewala.ecommerce.repository.ProductRepository;

public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Add a new product
    public Product addProduct(Product product) {
       return productRepository.save(product);
    }

    // Check whether product ID already exists
    public boolean productExists(int productId) {
        return productRepository.existsById(productId);
    }

    // Get all products
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Get product by ID
    public Product getProductById(int productId) {

        Product product = productRepository.findById(productId);

        if (product == null) {
            throw new ProductNotFoundException(
                    "Product with ID " + productId + " does not exist."
            );
        }

        return product;
    }

    // Search product by name
    public List<Product> searchByName(String productName) {

        String keyword = productName.trim().toLowerCase();

        return productRepository.findAll()
                .stream()
                .filter(product ->
                        product.getProductName()
                                .toLowerCase()
                                .contains(keyword))
                .toList();
    }

    // Search product by category
    public List<Product> searchByCategory(String category) {

        String keyword = category.trim().toLowerCase();

        return productRepository.findAll()
                .stream()
                .filter(product -> {

                    String productCategory =
                            product.getCategory()
                                    .trim()
                                    .toLowerCase();

                    // Exact or partial match
                    if (productCategory.contains(keyword)
                            || keyword.contains(productCategory)) {
                        return true;
                    }

                    // Typo-tolerant match
                    return isCloseMatch(productCategory, keyword);
                })
                .toList();
    }

    // Search product by brand
    public List<Product> searchByBrand(String brand) {

        String keyword = brand.trim().toLowerCase();

        return productRepository.findAll()
                .stream()
                .filter(product ->
                        product.getBrand()
                                .toLowerCase()
                                .contains(keyword))
                .toList();
    }

    // Search product by price range
    public List<Product> searchByPriceRange(
            double minPrice,
            double maxPrice) {

        return productRepository.findAll()
                .stream()
                .filter(product ->
                        product.getPrice() >= minPrice
                                && product.getPrice() <= maxPrice)
                .toList();
    }

    // Update product price
    public void updatePrice(
            int productId,
            double newPrice) {

        Product product = getProductById(productId);

        product.setPrice(newPrice);
    }

    // Update product quantity
    public void updateQuantity(
            int productId,
            int newQuantity) {

        if (newQuantity < 0) {
            throw new InvalidQuantityException(
                    "Quantity cannot be negative."
            );
        }

        Product product = getProductById(productId);

        product.setQuantity(newQuantity);
    }

    // Delete product by ID
    public void deleteProduct(int productId) {

        boolean deleted =
                productRepository.delete(productId);

        if (!deleted) {
            throw new ProductNotFoundException(
                    "Product with ID " + productId
                            + " does not exist."
            );
        }
    }

    // Sort products by price
    public List<Product> sortProductsByPrice() {

        return productRepository.findAll()
                .stream()
                .sorted((p1, p2) ->
                        Double.compare(
                                p1.getPrice(),
                                p2.getPrice()))
                .toList();
    }

    // ============================================================
    // FUZZY SEARCH
    // ============================================================

    private boolean isCloseMatch(
            String actual,
            String search) {

        /*
         * Allow small typing mistakes.
         *
         * laptop -> laptp
         * mobile -> mbile
         *
         * Maximum allowed difference = 1
         */
        int distance = calculateLevenshteinDistance(
                actual,
                search
        );

        return distance <= 1;
    }

    // Calculate Levenshtein distance
    private int calculateLevenshteinDistance(
            String first,
            String second) {

        int[][] dp =
                new int[first.length() + 1]
                      [second.length() + 1];

        // First column
        for (int i = 0; i <= first.length(); i++) {
            dp[i][0] = i;
        }

        // First row
        for (int j = 0; j <= second.length(); j++) {
            dp[0][j] = j;
        }

        // Calculate distance
        for (int i = 1; i <= first.length(); i++) {

            for (int j = 1; j <= second.length(); j++) {

                int cost;

                if (first.charAt(i - 1)
                        == second.charAt(j - 1)) {

                    cost = 0;

                } else {

                    cost = 1;
                }

                dp[i][j] = Math.min(
                        Math.min(
                                dp[i - 1][j] + 1,
                                dp[i][j - 1] + 1
                        ),
                        dp[i - 1][j - 1] + cost
                );
            }
        }

        return dp[first.length()][second.length()];
    }
}