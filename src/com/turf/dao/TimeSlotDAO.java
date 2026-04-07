package com.turf.dao;

import com.turf.exception.DatabaseException;
import com.turf.interfaces.Manageable;
import com.turf.model.TimeSlot;
import com.turf.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO: TimeSlotDAO
 * All JDBC operations for the time_slots table.
 * Uses Stored Procedure (GetAvailableSlots) for availability checking.
 * Demonstrates: CallableStatement, JDBC, implements Manageable.
 */
public class TimeSlotDAO implements Manageable<TimeSlot> {

    private Connection con;

    public TimeSlotDAO() {
        this.con = DBConnection.getConnection();
    }

    // -------------------------------------------------------
    //  ADD
    // -------------------------------------------------------
    @Override
    public boolean add(TimeSlot slot) {
        String sql = "INSERT INTO time_slots (turf_id, start_time, end_time) VALUES (?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt   (1, slot.getTurfId());
            ps.setString(2, slot.getStartTime());
            ps.setString(3, slot.getEndTime());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[SlotDAO] add() error: " + e.getMessage());
            return false;
        }
    }

    // -------------------------------------------------------
    //  UPDATE (toggle active/inactive)
    // -------------------------------------------------------
    @Override
    public boolean update(TimeSlot slot) {
        String sql = "UPDATE time_slots SET start_time=?, end_time=?, is_active=? WHERE slot_id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, slot.getStartTime());
            ps.setString(2, slot.getEndTime());
            ps.setInt   (3, slot.getIsActive() ? 1 : 0);
            ps.setInt   (4, slot.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[SlotDAO] update() error: " + e.getMessage());
            return false;
        }
    }

    // -------------------------------------------------------
    //  DELETE
    // -------------------------------------------------------
    @Override
    public boolean delete(int slotId) {
        String sql = "DELETE FROM time_slots WHERE slot_id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, slotId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[SlotDAO] delete() error: " + e.getMessage());
            return false;
        }
    }

    // -------------------------------------------------------
    //  GET BY ID
    // -------------------------------------------------------
    @Override
    public TimeSlot getById(int slotId) {
        String sql = "SELECT * FROM time_slots WHERE slot_id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, slotId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            System.err.println("[SlotDAO] getById() error: " + e.getMessage());
        }
        return null;
    }

    // -------------------------------------------------------
    //  GET SLOTS BY TURF
    // -------------------------------------------------------
    public List<TimeSlot> getSlotsByTurf(int turfId) throws DatabaseException {
        List<TimeSlot> list = new ArrayList<>();
        String sql = "SELECT * FROM time_slots WHERE turf_id=? AND is_active=1 ORDER BY start_time";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, turfId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Could not fetch slots.", e);
        }
        return list;
    }

    // -------------------------------------------------------
    //  GET AVAILABLE SLOTS — calls the Stored Procedure
    //  CALL GetAvailableSlots(turfId, date)
    // -------------------------------------------------------
    public List<TimeSlot> getAvailableSlots(int turfId, String date) throws DatabaseException {
        List<TimeSlot> list = new ArrayList<>();
        // Using CallableStatement to call stored procedure
        String sql = "{CALL GetAvailableSlots(?, ?)}";
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt   (1, turfId);
            cs.setString(2, date);
            ResultSet rs = cs.executeQuery();
            while (rs.next()) {
                TimeSlot slot = new TimeSlot(
                    rs.getInt   ("slot_id"),
                    turfId,
                    rs.getString("start_time"),
                    rs.getString("end_time"),
                    true
                );
                slot.setPricePerHour(rs.getDouble("price_per_hour"));
                list.add(slot);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not fetch available slots.", e);
        }
        return list;
    }

    // -------------------------------------------------------
    //  CHECK if a specific slot is available (used in booking)
    //  Uses a nested/subquery approach
    // -------------------------------------------------------
    public boolean isSlotAvailable(int turfId, int slotId, String date) {
        // Nested query: slot not in booked slots for this turf+date
        String sql = "SELECT COUNT(*) FROM bookings " +
                     "WHERE turf_id=? AND slot_id=? AND booking_date=? AND status='BOOKED'";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt   (1, turfId);
            ps.setInt   (2, slotId);
            ps.setString(3, date);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) == 0; // 0 means not booked = available
        } catch (SQLException e) {
            System.err.println("[SlotDAO] isSlotAvailable() error: " + e.getMessage());
        }
        return false;
    }

    private TimeSlot mapRow(ResultSet rs) throws SQLException {
        return new TimeSlot(
            rs.getInt    ("slot_id"),
            rs.getInt    ("turf_id"),
            rs.getString ("start_time"),
            rs.getString ("end_time"),
            rs.getInt    ("is_active") == 1
        );
    }
}
