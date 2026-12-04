package com.kodewala.ecommerce.exception;
public class ProductNotFoundException extends OrderException {
    private static final long serialVersionUID = 1L;
    public ProductNotFoundException(String message) { super(message); }
}
