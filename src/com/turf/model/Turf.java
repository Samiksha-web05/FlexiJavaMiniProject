package com.turf.model;

import com.turf.interfaces.Bookable;
import com.turf.interfaces.Displayable;

/**
 * MODEL: Turf
 * Extends BaseEntity, implements Bookable and Displayable.
 * Demonstrates: Multiple interface implementation, encapsulation.
 */
public class Turf extends BaseEntity implements Bookable, Displayable {

    private String  name;
    private String  city;
    private String  area;
    private String  surfaceType;
    private double  pricePerHour;
    private int     capacity;
    private String  status; // "ACTIVE" or "INACTIVE"

    // Constructor for new turf
    public Turf(String name, String city, String area, String surfaceType,
                double pricePerHour, int capacity) {
        super();
        this.name         = name;
        this.city         = city;
        this.area         = area;
        this.surfaceType  = surfaceType;
        this.pricePerHour = pricePerHour;
        this.capacity     = capacity;
        this.status       = "ACTIVE";
    }

    // Constructor for fetching from DB
    public Turf(int id, String name, String city, String area, String surfaceType,
                double pricePerHour, int capacity, String status) {
        super(id);
        this.name         = name;
        this.city         = city;
        this.area         = area;
        this.surfaceType  = surfaceType;
        this.pricePerHour = pricePerHour;
        this.capacity     = capacity;
        this.status       = status;
    }

    // --- Bookable interface methods ---
    @Override
    public boolean isAvailable() {
        return "ACTIVE".equalsIgnoreCase(this.status);
    }

    @Override
    public double getPrice() {
        return pricePerHour;
    }

    @Override
    public String getBookingDetails() {
        return "Turf: " + name + " | " + city + ", " + area
             + " | Rs." + pricePerHour + "/hr | Surface: " + surfaceType;
    }

    // --- Displayable interface method ---
    @Override
    public void display() {
        System.out.printf("  %-4d %-20s %-15s %-15s %-15s Rs.%-8.2f %d players%n",
            getId(), name, city, area, surfaceType, pricePerHour, capacity);
    }

    // --- BaseEntity abstract method ---
    @Override
    public boolean validate() {
        return name != null && !name.isEmpty()
            && city != null && !city.isEmpty()
            && pricePerHour > 0
            && capacity > 0;
    }

    // Getters and Setters
    public String getName()         { return name; }
    public void   setName(String n) { this.name = n; }

    public String getCity()         { return city; }
    public void   setCity(String c) { this.city = c; }

    public String getArea()         { return area; }
    public void   setArea(String a) { this.area = a; }

    public String getSurfaceType()         { return surfaceType; }
    public void   setSurfaceType(String s) { this.surfaceType = s; }

    public double getPricePerHour()        { return pricePerHour; }
    public void   setPricePerHour(double p){ this.pricePerHour = p; }

    public int  getCapacity()              { return capacity; }
    public void setCapacity(int c)         { this.capacity = c; }

    public String getStatus()              { return status; }
    public void   setStatus(String s)      { this.status = s; }

    @Override
    public String toString() {
        return "Turf[id=" + getId() + ", name=" + name + ", city=" + city + "]";
    }
}
