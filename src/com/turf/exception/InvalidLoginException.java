package com.turf.exception;

/** Thrown when login credentials are incorrect. */
public class InvalidLoginException extends TurfAppException {
    public InvalidLoginException() {
        super("Invalid email or password. Please try again.", 1002);
    }
    public InvalidLoginException(String message) {
        super(message, 1002);
    }
}
