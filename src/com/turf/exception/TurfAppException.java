package com.turf.exception;

/**
 * Base custom exception for the entire application.
 * All other custom exceptions extend this.
 * Demonstrates: Custom exception hierarchy, checked exceptions.
 */
public class TurfAppException extends Exception {
    private int errorCode;

    public TurfAppException(String message) { super(message); }

    public TurfAppException(String message, int errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public int getErrorCode() { return errorCode; }
}
