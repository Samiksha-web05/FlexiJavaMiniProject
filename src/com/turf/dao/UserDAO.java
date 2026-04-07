package com.turf.dao;

import com.turf.exception.DatabaseException;
import com.turf.exception.InvalidLoginException;
import com.turf.interfaces.Manageable;
import com.turf.model.Admin;
import com.turf.model.RegularUser;
import com.turf.model.User;
import com.turf.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO: UserDAO
 * Handles all JDBC operations for the users table.
 * Implements Manageable<User> — enforces add/update/delete/getById contract.
 * Demonstrates: JDBC, PreparedStatement, ResultSet, implements interface.
 */
public class UserDAO implements Manageable<User> {

    private Connection con;

    public UserDAO() {
        this.con = DBConnection.getConnection();
    }

    // -------------------------------------------------------
    //  ADD (INSERT a new user)
    // -------------------------------------------------------
    @Override
    public boolean add(User user) {
        String sql = "INSERT INTO users (name, email, phone, password, role) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPhone());
            ps.setString(4, user.getPassword());
            ps.setString(5, user.getRole());
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            System.err.println("[UserDAO] Email already registered: " + user.getEmail());
            return false;
        } catch (SQLException e) {
            System.err.println("[UserDAO] add() error: " + e.getMessage());
            return false;
        }
    }

    // -------------------------------------------------------
    //  UPDATE (edit user details)
    // -------------------------------------------------------
    @Override
    public boolean update(User user) {
        String sql = "UPDATE users SET name=?, phone=?, password=? WHERE user_id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getPhone());
            ps.setString(3, user.getPassword());
            ps.setInt   (4, user.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[UserDAO] update() error: " + e.getMessage());
            return false;
        }
    }

    // -------------------------------------------------------
    //  DELETE
    // -------------------------------------------------------
    @Override
    public boolean delete(int userId) {
        String sql = "DELETE FROM users WHERE user_id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[UserDAO] delete() error: " + e.getMessage());
            return false;
        }
    }

    // -------------------------------------------------------
    //  GET BY ID
    // -------------------------------------------------------
    @Override
    public User getById(int userId) {
        String sql = "SELECT * FROM users WHERE user_id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            System.err.println("[UserDAO] getById() error: " + e.getMessage());
        }
        return null;
    }

    // -------------------------------------------------------
    //  LOGIN — returns the User if credentials match
    // -------------------------------------------------------
    public User login(String email, String password) throws InvalidLoginException {
        String sql = "SELECT * FROM users WHERE email=? AND password=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            } else {
                throw new InvalidLoginException();
            }
        } catch (SQLException e) {
            throw new InvalidLoginException("Database error during login: " + e.getMessage());
        }
    }

    // -------------------------------------------------------
    //  CHECK if email already exists (for registration)
    // -------------------------------------------------------
    public boolean emailExists(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) {
            System.err.println("[UserDAO] emailExists() error: " + e.getMessage());
        }
        return false;
    }

    // -------------------------------------------------------
    //  GET ALL USERS (admin view)
    // -------------------------------------------------------
    public List<User> getAllUsers() throws DatabaseException {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY created_at DESC";
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Could not fetch users.", e);
        }
        return list;
    }

    // -------------------------------------------------------
    //  HELPER: map a ResultSet row to the right User subtype
    // -------------------------------------------------------
    private User mapRow(ResultSet rs) throws SQLException {
        int    id       = rs.getInt("user_id");
        String name     = rs.getString("name");
        String email    = rs.getString("email");
        String phone    = rs.getString("phone");
        String password = rs.getString("password");
        String role     = rs.getString("role");

        // Polymorphism: return Admin or RegularUser based on role
        if ("ADMIN".equals(role)) {
            return new Admin(id, name, email, phone, password);
        } else {
            return new RegularUser(id, name, email, phone, password);
        }
    }
}
