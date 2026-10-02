package com.kodewala.ecommerce.service;

import java.util.List;

import com.kodewala.ecommerce.exception.InvalidQuantityException;
import com.kodewala.ecommerce.exception.ProductNotFoundException;
import com.kodewala.ecommerce.model.Product;
import com.kodewala.ecommerce.repository.ProductRepository;

public class ProductService {

	private ProductRepository productRepository;

	public ProductService(ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	// Add a new Product
	public void addProduct(Product product) {
		productRepository.save(product);
	}

	// Get all products
	public List<Product> getAllProducts() {
		return productRepository.findAll();
	}

	// Get product by id
	public Product getProductById(int productId) {

		Product product = productRepository.findById(productId);

		if (product == null) {
			throw new ProductNotFoundException("Product with ID " + productId + " does not exist.");
		}

		return product;
	}

	// Search product by name
	public List<Product> searchByName(String productName) {

		return productRepository.findAll().stream()
				.filter(product -> product.getProductName().equalsIgnoreCase(productName)).toList();
	}
	
	// Search product by category
	public List<Product> searchByCategory(String category) {

	    return productRepository.findAll()
	            .stream()
	            .filter(product ->
	                    product.getCategory()
	                           .equalsIgnoreCase(category))
	            .toList();
	}
	
	// Search product by brand
	public List<Product> searchByBrand(String brand) {

	    return productRepository.findAll()
	            .stream()
	            .filter(product ->
	                    product.getBrand()
	                           .equalsIgnoreCase(brand))
	            .toList();
	}
	
	// Search product by price range
	public List<Product> searchByPriceRange(double minPrice, double maxPrice) {

	    return productRepository.findAll()
	            .stream()
	            .filter(product ->
	                    product.getPrice() >= minPrice
	                    && product.getPrice() <= maxPrice)
	            .toList();
	}
	
	// Update product price
	public void updatePrice(int productId, double newPrice) {

	    Product product = getProductById(productId);

	    product.setPrice(newPrice);
	}
	
	// Update product quantity
	public void updateQuantity(int productId, int newQuantity) {

	    if (newQuantity < 0) {
	        throw new InvalidQuantityException(
	                "Quantity cannot be negative."
	        );
	    }

	    Product product = getProductById(productId);

	    product.setQuantity(newQuantity);
	}
	
	// Delete product by id
	public void deleteProduct(int productId) {

	    boolean deleted = productRepository.delete(productId);

	    if (!deleted) {
	        throw new ProductNotFoundException(
	                "Product with ID " + productId + " does not exist."
	        );
	    }
	}
	
	// Sort products by price
	public List<Product> sortProductsByPrice() {

	    return productRepository.findAll()
	            .stream()
	            .sorted((p1, p2) ->
	                    Double.compare(p1.getPrice(), p2.getPrice()))
	            .toList();
	}
}