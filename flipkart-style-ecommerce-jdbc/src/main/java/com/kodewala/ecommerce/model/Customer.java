package com.kodewala.ecommerce.model;

public class Customer {
    private final long customerId;
    private final String fullName;
    private final String email;
    private final String phone;

    public Customer(long customerId, String fullName, String email, String phone) {
        this.customerId = customerId; this.fullName = fullName; this.email = email; this.phone = phone;
    }
    public long getCustomerId() { return customerId; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }

    @Override public String toString() {
        return "Customer{id=" + customerId + ", name='" + fullName + "', email='" + email + "'}";
    }
}
