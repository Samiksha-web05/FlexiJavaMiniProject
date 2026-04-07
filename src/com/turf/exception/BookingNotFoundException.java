package com.turf.exception;

/** Thrown when a booking ID is not found. */
public class BookingNotFoundException extends TurfAppException {
    public BookingNotFoundException(int bookingId) {
        super("Booking #" + bookingId + " was not found.", 1006);
    }
}
