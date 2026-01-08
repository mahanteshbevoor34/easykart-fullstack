package com.example.EasyKartBackend.exception;
/**
 * Thrown during any order processing failure (inventory, payment, etc.)
 */
public class OrderProcessingException extends RuntimeException {
    public OrderProcessingException(String msg) {
        super(msg);
    }
}