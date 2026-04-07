package com.turf.dao;

import com.turf.exception.DatabaseException;
import com.turf.exception.TurfNotFoundException;
import com.turf.interfaces.Manageable;
import com.turf.model.Turf;
import com.turf.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO: TurfDAO
 * All JDBC operations for the turfs table.
 * Demonstrates: JDBC PreparedStatement, ResultSet, implements Manageable.
 */
public class TurfDAO implements Manageable<Turf> {

    private Connection con;

    public TurfDAO() {
        this.con = DBConnection.getConnection();
    }

    // -------------------------------------------------------
    //  ADD
    // -------------------------------------------------------
    @Override
    public boolean add(Turf turf) {
        String sql = "INSERT INTO turfs (name, city, area, surface_type, price_per_hour, capacity) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, turf.getName());
            ps.setString(2, turf.getCity());
            ps.setString(3, turf.getArea());
            ps.setString(4, turf.getSurfaceType());
            ps.setDouble(5, turf.getPricePerHour());
            ps.setInt   (6, turf.getCapacity());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[TurfDAO] add() error: " + e.getMessage());
            return false;
        }
    }

    // -------------------------------------------------------
    //  UPDATE
    // -------------------------------------------------------
    @Override
    public boolean update(Turf turf) {
        String sql = "UPDATE turfs SET name=?, city=?, area=?, surface_type=?, "
                   + "price_per_hour=?, capacity=?, status=? WHERE turf_id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, turf.getName());
            ps.setString(2, turf.getCity());
            ps.setString(3, turf.getArea());
            ps.setString(4, turf.getSurfaceType());
            ps.setDouble(5, turf.getPricePerHour());
            ps.setInt   (6, turf.getCapacity());
            ps.setString(7, turf.getStatus());
            ps.setInt   (8, turf.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[TurfDAO] update() error: " + e.getMessage());
            return false;
        }
    }

    // -------------------------------------------------------
    //  DELETE (soft delete — set status to INACTIVE)
    // -------------------------------------------------------
    @Override
    public boolean delete(int turfId) {
        String sql = "UPDATE turfs SET status='INACTIVE' WHERE turf_id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, turfId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[TurfDAO] delete() error: " + e.getMessage());
            return false;
        }
    }

    // -------------------------------------------------------
    //  GET BY ID
    // -------------------------------------------------------
    @Override
    public Turf getById(int turfId) {
        String sql = "SELECT * FROM turfs WHERE turf_id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, turfId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            System.err.println("[TurfDAO] getById() error: " + e.getMessage());
        }
        return null;
    }

    // -------------------------------------------------------
    //  GET ALL ACTIVE TURFS
    // -------------------------------------------------------
    public List<Turf> getAllActiveTurfs() throws DatabaseException {
        List<Turf> list = new ArrayList<>();
        String sql = "SELECT * FROM turfs WHERE status='ACTIVE' ORDER BY city, name";
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Could not fetch turfs.", e);
        }
        return list;
    }

    // -------------------------------------------------------
    //  GET TURFS BY CITY
    // -------------------------------------------------------
    public List<Turf> getTurfsByCity(String city) throws DatabaseException {
        List<Turf> list = new ArrayList<>();
        String sql = "SELECT * FROM turfs WHERE UPPER(city)=UPPER(?) AND status='ACTIVE' ORDER BY name";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, city);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Could not fetch turfs by city.", e);
        }
        return list;
    }

    // -------------------------------------------------------
    //  GET ALL TURFS (admin — includes inactive)
    // -------------------------------------------------------
    public List<Turf> getAllTurfs() throws DatabaseException {
        List<Turf> list = new ArrayList<>();
        String sql = "SELECT * FROM turfs ORDER BY turf_id";
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Could not fetch all turfs.", e);
        }
        return list;
    }

    // -------------------------------------------------------
    //  GET REVENUE for a turf using the MySQL FUNCTION
    // -------------------------------------------------------
    public double getRevenue(int turfId) {
        String sql = "SELECT CalculateRevenue(?) AS revenue";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, turfId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble("revenue");
        } catch (SQLException e) {
            System.err.println("[TurfDAO] getRevenue() error: " + e.getMessage());
        }
        return 0.0;
    }

    // -------------------------------------------------------
    //  TURF RANKING — uses Window Function (RANK OVER)
    //  Returns: turf name, booking count, rank
    // -------------------------------------------------------
    public void printTurfRankings() {
        String sql =
            "SELECT t.name, COUNT(b.booking_id) AS total_bookings, " +
            "RANK() OVER (ORDER BY COUNT(b.booking_id) DESC) AS ranking " +
            "FROM turfs t " +
            "LEFT JOIN bookings b ON t.turf_id = b.turf_id " +
            "GROUP BY t.turf_id, t.name " +
            "ORDER BY ranking";
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\n  === Turf Popularity Rankings ===");
            System.out.printf("  %-4s %-22s %-10s%n", "Rank", "Turf", "Bookings");
            System.out.println("  " + "-".repeat(38));
            while (rs.next()) {
                System.out.printf("  %-4d %-22s %-10d%n",
                    rs.getInt("ranking"),
                    rs.getString("name"),
                    rs.getInt("total_bookings"));
            }
        } catch (SQLException e) {
            System.err.println("[TurfDAO] printTurfRankings() error: " + e.getMessage());
        }
    }

    // -------------------------------------------------------
    //  HELPER: map ResultSet row to Turf object
    // -------------------------------------------------------
    private Turf mapRow(ResultSet rs) throws SQLException {
        return new Turf(
            rs.getInt   ("turf_id"),
            rs.getString("name"),
            rs.getString("city"),
            rs.getString("area"),
            rs.getString("surface_type"),
            rs.getDouble("price_per_hour"),
            rs.getInt   ("capacity"),
            rs.getString("status")
        );
    }
}
