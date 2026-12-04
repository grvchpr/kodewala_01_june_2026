package com.kodewala.ecommerce.exception;
public class InsufficientStockException extends OrderException {
    private static final long serialVersionUID = 1L;
    public InsufficientStockException(String message) { super(message); }
}
