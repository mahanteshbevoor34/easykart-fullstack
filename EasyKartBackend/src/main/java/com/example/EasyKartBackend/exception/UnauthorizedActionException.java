package com.example.EasyKartBackend.exception;
/**
 * Thrown when a user attempts an action they are not authorized for.
 */
public class UnauthorizedActionException extends RuntimeException {
    public UnauthorizedActionException(String msg) {
        super(msg);
    }

}