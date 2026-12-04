package com.kodewala.ecommerce.exception;
public class CustomerNotFoundException extends OrderException {
    private static final long serialVersionUID = 1L;
    public CustomerNotFoundException(String message) { super(message); }
}
