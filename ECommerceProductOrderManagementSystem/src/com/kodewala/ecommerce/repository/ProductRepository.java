package com.kodewala.ecommerce.repository;

import java.util.ArrayList;
import java.util.List;

import com.kodewala.ecommerce.model.Product;

public class ProductRepository {

	private List<Product> products = new ArrayList<>();

	// Save product
	public void save(Product product) {
		products.add(product);
	}

	// Find all products
	public List<Product> findAll() {
		return products;
	}

	// Find product by id
	public Product findById(int productId) {

		for (Product product : products) {

			if (product.getProductId() == productId) {
				return product;
			}
		}

		return null;
	}
	
	// Delete product by id
	public boolean delete(int productId) {

	    return products.removeIf(
	        product -> product.getProductId() == productId
	    );
	}
}