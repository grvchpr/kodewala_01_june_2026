package com.kodewala.ecommerce.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.kodewala.ecommerce.model.Customer;

public class CustomerRepository {

    private final Map<Integer, Customer> customers = new HashMap<>();
    private int nextCustomerId = 1001;

    // Save customer and generate Customer ID automatically
    public Customer save(Customer customer) {

        int customerId = nextCustomerId++;

        customer.setCustomerId(customerId);
        customers.put(customerId, customer);

        return customer;
    }

    // Find customer by ID
    public Customer findById(int customerId) {
        return customers.get(customerId);
    }

    // Find all customers
    public List<Customer> findAll() {
        return new ArrayList<>(customers.values());
    }
}
