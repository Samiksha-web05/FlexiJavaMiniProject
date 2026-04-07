package com.turf.interfaces;

/**
 * INTERFACE: Manageable
 * Implemented by DAO classes to enforce standard CRUD contract.
 * Demonstrates: Interface with generics, polymorphic DAO design.
 */
public interface Manageable<T> {
    boolean add(T obj);
    boolean update(T obj);
    boolean delete(int id);
    T getById(int id);
}
