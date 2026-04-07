package com.turf.exception;

/** Thrown when a turf ID is not found in the database. */
public class TurfNotFoundException extends TurfAppException {
    public TurfNotFoundException(int turfId) {
        super("Turf with ID " + turfId + " does not exist.", 1003);
    }
}
