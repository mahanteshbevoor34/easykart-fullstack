package com.example.EasyKartBackend.exception;
/**
 * Thrown when Razorpay payment fails or callback signature is invalid.
 */
public class PaymentFailedException extends RuntimeException {
    public PaymentFailedException(String msg) {
        super(msg);
    }
}