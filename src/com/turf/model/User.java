package com.turf.model;

import com.turf.interfaces.Displayable;

/**
 * MODEL: User
 * Extends BaseEntity — inherits id and createdAt.
 * Implements Displayable — can print itself.
 * Demonstrates: Inheritance, encapsulation, interface implementation.
 */
public class User extends BaseEntity implements Displayable {

    private String name;
    private String email;
    private String phone;
    private String password;
    private String role; // "USER" or "ADMIN"

    // Constructor for creating a new user (no ID yet)
    public User(String name, String email, String phone, String password, String role) {
        super();
        this.name     = name;
        this.email    = email;
        this.phone    = phone;
        this.password = password;
        this.role     = role;
    }

    // Constructor for fetching from DB (has ID)
    public User(int id, String name, String email, String phone, String password, String role) {
        super(id);
        this.name     = name;
        this.email    = email;
        this.phone    = phone;
        this.password = password;
        this.role     = role;
    }

    // Polymorphism: override validate() from BaseEntity
    @Override
    public boolean validate() {
        return name != null && !name.trim().isEmpty()
            && email != null && email.contains("@")
            && phone != null && phone.length() >= 10
            && password != null && password.length() >= 4;
    }

    // Polymorphism: override display() from Displayable
    @Override
    public void display() {
        System.out.println("------------------------------");
        System.out.println("  User ID   : " + getId());
        System.out.println("  Name      : " + name);
        System.out.println("  Email     : " + email);
        System.out.println("  Phone     : " + phone);
        System.out.println("  Role      : " + role);
        System.out.println("------------------------------");
    }

    // Getters and Setters (Encapsulation)
    public String getName()     { return name; }
    public void   setName(String name) { this.name = name; }

    public String getEmail()    { return email; }
    public void   setEmail(String email) { this.email = email; }

    public String getPhone()    { return phone; }
    public void   setPhone(String phone) { this.phone = phone; }

    public String getPassword() { return password; }
    public void   setPassword(String password) { this.password = password; }

    public String getRole()     { return role; }
    public void   setRole(String role) { this.role = role; }

    @Override
    public String toString() {
        return "User[id=" + getId() + ", name=" + name + ", role=" + role + "]";
    }
}
