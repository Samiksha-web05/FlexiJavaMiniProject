package com.turf.model;

import com.turf.interfaces.Bookable;
import com.turf.interfaces.Displayable;

/**
 * MODEL: TimeSlot
 * Extends BaseEntity, implements Bookable and Displayable.
 * Demonstrates: Interface implementation, encapsulation.
 */
public class TimeSlot extends BaseEntity implements Bookable, Displayable {

    private int     turfId;
    private String  startTime; // stored as "HH:MM:SS" string from DB
    private String  endTime;
    private boolean isActive;
    private double  pricePerHour; // carried from turf for convenience

    public TimeSlot(int turfId, String startTime, String endTime) {
        super();
        this.turfId    = turfId;
        this.startTime = startTime;
        this.endTime   = endTime;
        this.isActive  = true;
    }

    public TimeSlot(int id, int turfId, String startTime, String endTime, boolean isActive) {
        super(id);
        this.turfId    = turfId;
        this.startTime = startTime;
        this.endTime   = endTime;
        this.isActive  = isActive;
    }

    // --- Bookable interface ---
    @Override
    public boolean isAvailable() { return isActive; }

    @Override
    public double getPrice() { return pricePerHour; }

    @Override
    public String getBookingDetails() {
        return "Slot #" + getId() + " | " + startTime + " - " + endTime;
    }

    // --- Displayable ---
    @Override
    public void display() {
        System.out.printf("  Slot %-4d  %s - %s   Rs.%.2f%n",
            getId(), startTime, endTime, pricePerHour);
    }

    // --- BaseEntity ---
    @Override
    public boolean validate() {
        return turfId > 0 && startTime != null && endTime != null;
    }

    // Getters and Setters
    public int     getTurfId()               { return turfId; }
    public void    setTurfId(int turfId)     { this.turfId = turfId; }

    public String  getStartTime()            { return startTime; }
    public void    setStartTime(String s)    { this.startTime = s; }

    public String  getEndTime()              { return endTime; }
    public void    setEndTime(String e)      { this.endTime = e; }

    public boolean getIsActive()             { return isActive; }
    public void    setIsActive(boolean a)    { this.isActive = a; }

    public double  getPricePerHour()         { return pricePerHour; }
    public void    setPricePerHour(double p) { this.pricePerHour = p; }
}
