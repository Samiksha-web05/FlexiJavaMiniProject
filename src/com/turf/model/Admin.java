package com.turf.model;

/**
 * MODEL: Admin
 * Extends User — inherits all user properties.
 * Adds admin-specific behavior: manageBooking(), generateReport().
 * Demonstrates: Inheritance, method overriding (polymorphism).
 */
public class Admin extends User {

    private String adminCode; // extra field only admins have

    public Admin(int id, String name, String email, String phone, String password) {
        super(id, name, email, phone, password, "ADMIN");
        this.adminCode = "ADMIN-" + id;
    }

    public Admin(String name, String email, String phone, String password) {
        super(name, email, phone, password, "ADMIN");
    }

    // Admin-specific method
    public void manageBooking(int bookingId, String newStatus) {
        System.out.println("[Admin] Updating booking #" + bookingId + " to: " + newStatus);
    }

    // Overriding display() — Admin gets a special display
    @Override
    public void display() {
        System.out.println("==============================");
        System.out.println("  ADMIN PROFILE");
        System.out.println("  ID         : " + getId());
        System.out.println("  Name       : " + getName());
        System.out.println("  Email      : " + getEmail());
        System.out.println("  Admin Code : " + adminCode);
        System.out.println("==============================");
    }

    // validate() inherited from User — still works
    @Override
    public boolean validate() {
        return super.validate(); // reuse parent validation
    }

    public String getAdminCode() { return adminCode; }
}
