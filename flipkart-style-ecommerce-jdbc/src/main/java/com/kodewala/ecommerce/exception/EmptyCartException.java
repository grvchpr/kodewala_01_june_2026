package com.kodewala.ecommerce.exception;
public class EmptyCartException extends OrderException {
    private static final long serialVersionUID = 1L;
    public EmptyCartException(String message) { super(message); }
}
