package com.turf.interfaces;

/**
 * INTERFACE: Bookable
 * Implemented by any entity that can be booked (Turf, TimeSlot).
 * Demonstrates: Interface usage in Java OOP.
 */
public interface Bookable {
    boolean isAvailable();
    double getPrice();
    String getBookingDetails();
}
