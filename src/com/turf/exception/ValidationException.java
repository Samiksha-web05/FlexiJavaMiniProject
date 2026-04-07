package com.turf.exception;

/** Thrown when a model's validate() method fails. */
public class ValidationException extends TurfAppException {
    public ValidationException(String field) {
        super("Validation failed for: " + field + ". Please check your input.", 1005);
    }
}
