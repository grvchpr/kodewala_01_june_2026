
package com.ecommerce.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

import com.ecommerce.dao.ProductDAO;
import com.ecommerce.entity.Products;
import com.ecommerce.exception.InvalidProductException;
import com.ecommerce.exception.ProductNotFoundException;

public class ProductService {

    private final ProductDAO productDAO = new ProductDAO();

    // Add a new product
    public Products addProduct(Products product)
            throws SQLException {

        validateProduct(product);

        return productDAO.addProduct(product);
    }

    // Find a product by ID
    public Products getProductById(int productId)
            throws SQLException {

        validateProductId(productId);

        Products product = productDAO.findById(productId);

        if (product == null) {
            throw new ProductNotFoundException(
                    "Product not found with ID: " + productId);
        }

        return product;
    }

    // Retrieve all products
    public List<Products> getAllProducts()
            throws SQLException {

        return productDAO.findAll();
    }

    // Search products by name, category, or brand
    public List<Products> searchProducts(String keyword)
            throws SQLException {

        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllProducts();
        }

        return productDAO.search(keyword.trim());
    }

    // Search products by category
    public List<Products> searchByCategory(String category)
            throws SQLException {

        if (category == null || category.trim().isEmpty()) {
            throw new InvalidProductException(
                    "Category cannot be empty.");
        }

        String searchCategory = category.trim().toLowerCase();

        return getAllProducts().stream()
                .filter(product -> product.getCategory() != null
                        && product.getCategory().toLowerCase()
                                .contains(searchCategory))
                .collect(Collectors.toList());
    }

    // Search products by brand
    public List<Products> searchByBrand(String brand)
            throws SQLException {

        if (brand == null || brand.trim().isEmpty()) {
            throw new InvalidProductException(
                    "Brand cannot be empty.");
        }

        String searchBrand = brand.trim().toLowerCase();

        return getAllProducts().stream()
                .filter(product -> product.getBrand() != null
                        && product.getBrand().toLowerCase()
                                .contains(searchBrand))
                .collect(Collectors.toList());
    }

    // Search products within a price range
    public List<Products> searchByPriceRange(
            BigDecimal minPrice, BigDecimal maxPrice)
            throws SQLException {

        if (minPrice == null || maxPrice == null) {
            throw new InvalidProductException(
                    "Minimum and maximum prices are required.");
        }

        if (minPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidProductException(
                    "Minimum price cannot be negative.");
        }

        if (maxPrice.compareTo(minPrice) < 0) {
            throw new InvalidProductException(
                    "Maximum price cannot be less than minimum price.");
        }

        return getAllProducts().stream()
                .filter(product ->
                        product.getPrice().compareTo(minPrice) >= 0
                        && product.getPrice().compareTo(maxPrice) <= 0)
                .collect(Collectors.toList());
    }

    // Update product price
    public void updatePrice(int productId, BigDecimal price)
            throws SQLException {

        validateProductId(productId);

        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidProductException(
                    "Product price must be zero or greater.");
        }

        Products existingProduct = productDAO.findById(productId);

        if (existingProduct == null) {
            throw new ProductNotFoundException(
                    "Product not found with ID: " + productId);
        }

        productDAO.updatePrice(productId, price);
    }

    // Update product inventory quantity
    public void updateQuantity(int productId, int quantity)
            throws SQLException {

        validateProductId(productId);

        if (quantity < 0) {
            throw new InvalidProductException(
                    "Product quantity cannot be negative.");
        }

        Products existingProduct = productDAO.findById(productId);

        if (existingProduct == null) {
            throw new ProductNotFoundException(
                    "Product not found with ID: " + productId);
        }

        productDAO.updateQuantity(productId, quantity);
    }

    // Delete a product
    public void deleteProduct(int productId)
            throws SQLException {

        validateProductId(productId);

        Products existingProduct = productDAO.findById(productId);

        if (existingProduct == null) {
            throw new ProductNotFoundException(
                    "Product not found with ID: " + productId);
        }

        productDAO.deleteProduct(productId);
    }

    // Validate product ID
    private void validateProductId(int productId) {

        if (productId <= 0) {
            throw new InvalidProductException(
                    "Product ID must be positive.");
        }
    }

    // Validate product details
    private void validateProduct(Products product) {

        if (product == null) {
            throw new InvalidProductException(
                    "Product details cannot be null.");
        }

        if (product.getProductName() == null
                || product.getProductName().trim().isEmpty()) {
            throw new InvalidProductException(
                    "Product name is required.");
        }

        if (product.getProductName().trim().length() > 150) {
            throw new InvalidProductException(
                    "Product name cannot exceed 150 characters.");
        }

        if (product.getPrice() == null
                || product.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidProductException(
                    "Product price must be zero or greater.");
        }

        if (product.getQuantity() < 0) {
            throw new InvalidProductException(
                    "Product quantity cannot be negative.");
        }

        if (product.getCategory() != null
                && product.getCategory().length() > 100) {
            throw new InvalidProductException(
                    "Category cannot exceed 100 characters.");
        }

        if (product.getBrand() != null
                && product.getBrand().length() > 100) {
            throw new InvalidProductException(
                    "Brand cannot exceed 100 characters.");
        }
    }
}
