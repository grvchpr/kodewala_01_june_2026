package com.kodewala.ecommerce.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.kodewala.ecommerce.model.Customer;

public class CustomerRepository {

	private Map<Integer, Customer> customers = new HashMap<>();

	// Save customer
	public void save(Customer customer) {
		customers.put(customer.getCustomerId(), customer);
	}

	// Find customer by id
	public Customer findById(int customerId) {
		return customers.get(customerId);
	}

	// Find all customers
	public List<Customer> findAll() {
		return new ArrayList<>(customers.values());
	}

}