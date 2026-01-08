package com.example.EasyKartBackend.exception;
/**
 * Thrown when request input is invalid or malformed.
 */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String msg) {
        super(msg);
    }
}