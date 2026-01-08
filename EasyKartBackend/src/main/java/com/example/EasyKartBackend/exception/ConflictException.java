package com.example.EasyKartBackend.exception;
/**
 * Thrown when a resource already exists or conflicts with current state.
 */
public class ConflictException extends RuntimeException {
    public ConflictException(String msg) {
        super(msg);
    }
}