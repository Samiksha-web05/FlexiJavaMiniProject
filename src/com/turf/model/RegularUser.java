package com.turf.model;

/**
 * MODEL: RegularUser
 * Extends User — adds regular-user-specific behavior.
 * Demonstrates: Inheritance, polymorphism (overrides display).
 */
public class RegularUser extends User {

    private int totalBookings; // tracks how many bookings this user made

    public RegularUser(int id, String name, String email, String phone, String password) {
        super(id, name, email, phone, password, "USER");
        this.totalBookings = 0;
    }

    public RegularUser(String name, String email, String phone, String password) {
        super(name, email, phone, password, "USER");
        this.totalBookings = 0;
    }

    // User-specific method
    public void incrementBookings() {
        this.totalBookings++;
    }

    // Overriding display() — shows user's booking count
    @Override
    public void display() {
        System.out.println("------------------------------");
        System.out.println("  USER PROFILE");
        System.out.println("  ID             : " + getId());
        System.out.println("  Name           : " + getName());
        System.out.println("  Email          : " + getEmail());
        System.out.println("  Phone          : " + getPhone());
        System.out.println("  Total Bookings : " + totalBookings);
        System.out.println("------------------------------");
    }

    public int getTotalBookings() { return totalBookings; }
    public void setTotalBookings(int n) { this.totalBookings = n; }
}
