package com.turf.model;

import com.turf.interfaces.Displayable;

/**
 * MODEL: Booking
 * Extends BaseEntity. Represents one booking record.
 * Demonstrates: Inheritance, encapsulation.
 */
public class Booking extends BaseEntity implements Displayable {

    private int    userId;
    private int    turfId;
    private int    slotId;
    private String bookingDate;  // format: "YYYY-MM-DD"
    private String status;       // BOOKED / CANCELLED / COMPLETED
    private double totalAmount;

    // Extra fields for display (populated via JOIN queries)
    private String turfName;
    private String userName;
    private String startTime;
    private String endTime;
    private String city;

    // Constructor for creating a new booking
    public Booking(int userId, int turfId, int slotId, String bookingDate, double totalAmount) {
        super();
        this.userId       = userId;
        this.turfId       = turfId;
        this.slotId       = slotId;
        this.bookingDate  = bookingDate;
        this.totalAmount  = totalAmount;
        this.status       = "BOOKED";
    }

    // Constructor for fetching from DB
    public Booking(int id, int userId, int turfId, int slotId,
                   String bookingDate, String status, double totalAmount) {
        super(id);
        this.userId      = userId;
        this.turfId      = turfId;
        this.slotId      = slotId;
        this.bookingDate = bookingDate;
        this.status      = status;
        this.totalAmount = totalAmount;
    }

    @Override
    public boolean validate() {
        return userId > 0 && turfId > 0 && slotId > 0
            && bookingDate != null && !bookingDate.isEmpty()
            && totalAmount >= 0;
    }

    @Override
    public void display() {
        System.out.println("  ----------------------------------------");
        System.out.println("  Booking ID   : " + getId());
        System.out.println("  Turf         : " + (turfName  != null ? turfName  : turfId));
        System.out.println("  City         : " + (city      != null ? city      : "-"));
        System.out.println("  Time         : " + (startTime != null ? startTime + " - " + endTime : slotId + ""));
        System.out.println("  Date         : " + bookingDate);
        System.out.printf ("  Amount       : Rs. %.2f%n", totalAmount);
        System.out.println("  Status       : " + status);
        System.out.println("  ----------------------------------------");
    }

    // Getters and Setters
    public int    getUserId()             { return userId; }
    public void   setUserId(int u)        { this.userId = u; }

    public int    getTurfId()             { return turfId; }
    public void   setTurfId(int t)        { this.turfId = t; }

    public int    getSlotId()             { return slotId; }
    public void   setSlotId(int s)        { this.slotId = s; }

    public String getBookingDate()        { return bookingDate; }
    public void   setBookingDate(String d){ this.bookingDate = d; }

    public String getStatus()             { return status; }
    public void   setStatus(String s)     { this.status = s; }

    public double getTotalAmount()        { return totalAmount; }
    public void   setTotalAmount(double a){ this.totalAmount = a; }

    public String getTurfName()           { return turfName; }
    public void   setTurfName(String t)   { this.turfName = t; }

    public String getUserName()           { return userName; }
    public void   setUserName(String u)   { this.userName = u; }

    public String getStartTime()          { return startTime; }
    public void   setStartTime(String s)  { this.startTime = s; }

    public String getEndTime()            { return endTime; }
    public void   setEndTime(String e)    { this.endTime = e; }

    public String getCity()               { return city; }
    public void   setCity(String c)       { this.city = c; }
}
