package com.kodewala.ecommerce.exception;
public class OrderPersistenceException extends OrderException {
    private static final long serialVersionUID = 1L;
    public OrderPersistenceException(String message, Throwable cause) { super(message, cause); }
}
