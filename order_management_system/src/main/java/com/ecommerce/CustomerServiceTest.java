
package com.ecommerce;

import com.ecommerce.entity.Customers;
import com.ecommerce.service.CustomerService;
import com.ecommerce.util.ConsoleUI;

public class CustomerServiceTest {

    public static void main(String[] args) {

        CustomerService customerService = new CustomerService();

        try {
            Customers customer = new Customers();
            customer.setName("Test Customer");
            customer.setEmail("test.customer.2@example.com");
            customer.setMobile("9876543210");
            customer.setAddress("Bengaluru, India");

            Customers savedCustomer =
                    customerService.registerCustomer(customer);

            ConsoleUI.header("Customer Registered Successfully");
            ConsoleUI.field("Customer ID",
                    savedCustomer.getCustomerId());
            ConsoleUI.field("Name", savedCustomer.getName());
            ConsoleUI.field("Email", savedCustomer.getEmail());
            ConsoleUI.field("Mobile", savedCustomer.getMobile());
            ConsoleUI.field("Address", savedCustomer.getAddress());
            ConsoleUI.success("Customer saved to database");

            Customers foundCustomer =
                    customerService.getCustomerById(
                            savedCustomer.getCustomerId());

            ConsoleUI.header("Customer Details");
            ConsoleUI.field("Customer ID",
                    foundCustomer.getCustomerId());
            ConsoleUI.field("Name", foundCustomer.getName());
            ConsoleUI.field("Email", foundCustomer.getEmail());
            ConsoleUI.field("Mobile", foundCustomer.getMobile());
            ConsoleUI.field("Address", foundCustomer.getAddress());
            ConsoleUI.success("Customer retrieved successfully");

        } catch (Exception e) {
            ConsoleUI.error(e.getMessage());
        }
    }
}
