package com.turf.exception;

/** Wraps SQL/JDBC errors into a clean application-level exception. */
public class DatabaseException extends TurfAppException {
    public DatabaseException(String message) {
        super("Database error: " + message, 1004);
    }
    public DatabaseException(String message, Throwable cause) {
        super("Database error: " + message, 1004);
        initCause(cause);
    }
}
