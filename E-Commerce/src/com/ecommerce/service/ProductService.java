package com.ecommerce.service;

import java.util.ArrayList;
import java.util.List;

import com.ecommerce.exception.InvalidQuantityException;
import com.ecommerce.exception.ProductNotFoundExeption;
import com.ecommerce.model.Product;
import com.ecommerce.repository.ProductRepository;

public class ProductService {
	private final ProductRepository productRepository;

	public ProductService(ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	// add New Product
	public void addProduct(Product product) {
		productRepository.addProduct(product);
	}
	
	// get Product By Id
	public Product getProductById(int productId) {
		Product product = productRepository.findProductById(productId);
		
		if(product == null) {
			throw new ProductNotFoundExeption(
					"Product with ID '"+productId+"' does not exist."
			);
		}
	return product;
	}
	
	// get All Products
	public List<Product> getAllProducts(){
		return new ArrayList<Product>();
	}
	
	// check whether producId already exist
	public boolean productIdExist(int productId) {
		return productRepository.existProductId(productId);
	}
	
	// search Products by Name
	public List<Product> searchProductByName(String productName){
		return productRepository.findAll()
				.stream()
				.filter(product -> product.getProductName()
						.equalsIgnoreCase(productName))
				.toList();
	}
	
	// search Product by Category
	public List<Product> searchProductByCategory(String productCategory){
		return productRepository.findAll()
				.stream()
				.filter(product -> product.getCategory()
						.equalsIgnoreCase(productCategory))
				.toList();
	}
	
	// search Product by Brand
	public List<Product> searchProductByBrand(String productBrand){
		return productRepository.findAll()
				.stream()
				.filter(product -> product.getBrand()
						.equalsIgnoreCase(productBrand))
				.toList();
	}
	
	// search Product by Price Range
	public List<Product> searchProductByPriceRange(
			double minPrice,
			double maxPrice){
		return productRepository.findAll()
				.stream()
				.filter(product -> product.getPrice() >= minPrice
				&& product.getPrice() <= maxPrice)
				.toList();
	}
	
	// update Product Price
	public void updateProductPrice(int productId, double newPrice) {
		Product product = getProductById(productId);
		product.setPrice(newPrice);
	}
	
	// update Product Quantity
	public void updateProductQuantity(int productId, int newQuantity) {
		if (newQuantity < 0) {
            throw new InvalidQuantityException(
                    "Quantity cannot be negative."
            );
        }
		Product product = getProductById(productId);
		product.setQuantity(newQuantity);
	}
	
	// delete Product by Id
	public void deleteProductById(int productId) {
		boolean deleted = productRepository.deleteProductById(productId);
		
		if(!deleted) {
			throw new ProductNotFoundExeption(
					"Product with ID '"+productId+"' does not exist."
					);
		}
	}
	
	// sort Products by Price
	public List<Product> sortProductsByPrice(){
		
		return productRepository.findAll()
				.stream()
				.sorted((p1, p2) -> 
				Double.compare(p1.getPrice(), p2.getPrice()))
				.toList();
	}
}
