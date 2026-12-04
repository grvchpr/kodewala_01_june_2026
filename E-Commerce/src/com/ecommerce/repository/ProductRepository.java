package com.ecommerce.repository;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.ecommerce.model.Product;

public class ProductRepository {

	private final List<Product> products = new ArrayList<>();
	private final Set<Integer> productIds = new HashSet<>();

	// Add Products
	public void addProduct(Product product) {
		if (!productIds.add(product.getProductId())) {
			throw new IllegalArgumentException(
					"Product with ID: "+product.getProductId()+" already exist."
			);
		}
	products.add(product);
	}
	
	// Find all Products
	public List<Product> findAll(){
		return new ArrayList<Product>();
	}
	
	// get Product by Id
	public Product findProductById(int productId) {
		for(Product product : products) {
			if(product.getProductId() == productId) {
				return product;
			}
		}
		return null;
	}
	
	// exist productId
	public boolean existProductId(int productId) {
		return  productIds.contains(productId);
	}
	
	// delete Product By ID
	public boolean deleteProductById(int productId) {
		boolean removed = products.removeIf(
				product -> product.getProductId() == productId
		);
		if(removed) {
			productIds.remove(productId);
		}
		return true;
	}
}
