package com.ecommerce.service;

import java.util.ArrayList;
import java.util.List;

import com.ecommerce.exception.CustomerNotFoundException;
import com.ecommerce.model.Customer;
import com.ecommerce.repository.CustomerRepository;

public class CustomerService {
	private final CustomerRepository customerRepository;

	public CustomerService(CustomerRepository customerRepository) {
		this.customerRepository = customerRepository;
	}

	// register New Customer
	public void registerCustomer(Customer customer) {
		customerRepository.addCustomer(customer);
	}
	
	// get Customer By Id
	public Customer getCustomerById(int customerId) {
		Customer customer = customerRepository.getCustomerById(customerId);
		
		if(customer == null) {
			throw new CustomerNotFoundException(
					"Customer with ID '"+ customerId+"' does not exist."
		);
		}
		return customer;
	}
	
	// get All Customers
	public List<Customer> getAllCustomer(){
		return new ArrayList<Customer>();
	}
	
	// update Address
	public void updateAddress(int customerId, String newAddress) {
		Customer customer = getCustomerById(customerId);
		customer.setAddress(newAddress);
	}
}
