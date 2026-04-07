package com.turf.exception;

/** Thrown when a time slot is already booked for the requested date. */
public class SlotUnavailableException extends TurfAppException {
    public SlotUnavailableException(int slotId, String date) {
        super("Slot #" + slotId + " is already booked on " + date
              + ". Please choose another slot.", 1001);
    }
}
