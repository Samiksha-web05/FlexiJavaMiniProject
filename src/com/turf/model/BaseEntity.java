package com.turf.model;

import java.time.LocalDateTime;

/**
 * ABSTRACT CLASS: BaseEntity
 * Parent of all model classes. Holds common fields: id and createdAt.
 * Declares abstract method validate() — each child must implement its own rules.
 * Demonstrates: Abstract class, encapsulation, abstraction.
 */
public abstract class BaseEntity {

    // Encapsulation: private fields with getters/setters
    private int id;
    private LocalDateTime createdAt;

    // Default constructor
    public BaseEntity() {
        this.createdAt = LocalDateTime.now();
    }

    public BaseEntity(int id) {
        this.id = id;
        this.createdAt = LocalDateTime.now();
    }

    // Abstract method — forces every subclass to define its own validation
    public abstract boolean validate();

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
