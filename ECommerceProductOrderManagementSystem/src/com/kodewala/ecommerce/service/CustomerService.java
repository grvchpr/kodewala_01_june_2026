package com.kodewala.ecommerce.service;

import java.util.List;

import com.kodewala.ecommerce.exception.CustomerNotFoundException;
import com.kodewala.ecommerce.model.Customer;
import com.kodewala.ecommerce.repository.CustomerRepository;

public class CustomerService {

    private CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }
    
    // Register a new customer
    public void registerCustomer(Customer customer) {
        customerRepository.save(customer);
    }
    
    // Get customer by ID
    public Customer getCustomerById(int customerId) {

        Customer customer = customerRepository.findById(customerId);

        if (customer == null) {
            throw new CustomerNotFoundException(
                    "Customer with ID " + customerId + " does not exist."
            );
        }

        return customer;
    }
    // Get all customers
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }
    
    // Update customer address
    public void updateAddress(int customerId, String newAddress) {

        Customer customer = getCustomerById(customerId);

        customer.setAddress(newAddress);
    }
}