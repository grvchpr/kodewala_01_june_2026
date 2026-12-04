
package com.ecommerce.service;

import java.sql.SQLException;
import java.util.List;

import com.ecommerce.dao.CustomerDAO;
import com.ecommerce.entity.Customers;
import com.ecommerce.exception.CustomerNotFoundException;
import com.ecommerce.exception.InvalidCustomerException;

public class CustomerService {

    private final CustomerDAO customerDAO = new CustomerDAO();

    public Customers registerCustomer(Customers customer)
            throws SQLException {

        validateCustomer(customer);

        return customerDAO.addCustomer(customer);
    }

    public Customers getCustomerById(int customerId)
            throws SQLException {

        if (customerId <= 0) {
            throw new InvalidCustomerException(
                    "Customer ID must be positive.");
        }

        Customers customer = customerDAO.findById(customerId);

        if (customer == null) {
            throw new CustomerNotFoundException(
                    "Customer not found with ID: " + customerId);
        }

        return customer;
    }

    public List<Customers> getAllCustomers()
            throws SQLException {

        return customerDAO.findAll();
    }

    public void updateAddress(int customerId, String address)
            throws SQLException {

        if (customerId <= 0) {
            throw new InvalidCustomerException(
                    "Customer ID must be positive.");
        }

        if (address == null || address.trim().isEmpty()) {
            throw new InvalidCustomerException(
                    "Customer address cannot be empty.");
        }

        if (address.trim().length() > 255) {
            throw new InvalidCustomerException(
                    "Customer address cannot exceed 255 characters.");
        }

        Customers existingCustomer = customerDAO.findById(customerId);

        if (existingCustomer == null) {
            throw new CustomerNotFoundException(
                    "Customer not found with ID: " + customerId);
        }

        customerDAO.updateAddress(customerId, address.trim());
    }

    public void deleteCustomer(int customerId)
            throws SQLException {

        if (customerId <= 0) {
            throw new InvalidCustomerException(
                    "Customer ID must be positive.");
        }

        Customers customer = customerDAO.findById(customerId);

        if (customer == null) {
            throw new CustomerNotFoundException(
                    "Customer not found with ID: " + customerId);
        }

        customerDAO.deleteCustomer(customerId);
    }

    private void validateCustomer(Customers customer) {

        if (customer == null) {
            throw new InvalidCustomerException(
                    "Customer details cannot be null.");
        }

        if (customer.getName() == null
                || customer.getName().trim().isEmpty()) {
            throw new InvalidCustomerException(
                    "Customer name is required.");
        }

        if (customer.getName().trim().length() > 100) {
            throw new InvalidCustomerException(
                    "Customer name cannot exceed 100 characters.");
        }

        if (customer.getEmail() == null
                || !customer.getEmail().trim()
                        .matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new InvalidCustomerException(
                    "Please enter a valid email address.");
        }

        if (customer.getEmail().trim().length() > 150) {
            throw new InvalidCustomerException(
                    "Email cannot exceed 150 characters.");
        }

        if (customer.getMobile() != null
                && customer.getMobile().length() > 20) {
            throw new InvalidCustomerException(
                    "Mobile number cannot exceed 20 characters.");
        }

        if (customer.getAddress() != null
                && customer.getAddress().length() > 255) {
            throw new InvalidCustomerException(
                    "Address cannot exceed 255 characters.");
        }
    }
}
