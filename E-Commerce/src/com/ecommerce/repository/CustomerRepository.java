package com.ecommerce.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.ecommerce.model.Customer;

public class CustomerRepository {

	private final Map<Integer, Customer> customers = new HashMap<>();

	// add Customer
	public void addCustomer(Customer customer) {
		customers.put(customer.getCustomerId(), customer);
	}

	// get Customer Buy Id
	public Customer getCustomerById(int customerId) {
		return customers.get(customerId);
	}

	// get All Customers
	public List<Customer> getAllCustomer() {
		return new ArrayList<Customer>(customers.values());
	}
}
