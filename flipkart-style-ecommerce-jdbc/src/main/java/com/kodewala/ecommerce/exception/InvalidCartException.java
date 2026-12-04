package com.kodewala.ecommerce.exception;
public class InvalidCartException extends OrderException {
    private static final long serialVersionUID = 1L;
    public InvalidCartException(String message) { super(message); }
}
