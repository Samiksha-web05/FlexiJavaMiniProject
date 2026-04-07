package com.turf.dao;

import com.turf.exception.DatabaseException;
import com.turf.exception.SlotUnavailableException;
import com.turf.interfaces.Manageable;
import com.turf.model.Booking;
import com.turf.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO: BookingDAO
 * Core booking operations. Uses transactions to ensure data integrity.
 * Uses stored procedures, nested queries, GROUP BY, and JOINs.
 * Demonstrates: Transactions, CallableStatement, advanced SQL in Java.
 */
public class BookingDAO implements Manageable<Booking> {

    private Connection con;

    public BookingDAO() {
        this.con = DBConnection.getConnection();
    }

    // -------------------------------------------------------
    //  ADD — CREATE A BOOKING (uses transaction)
    // -------------------------------------------------------
    @Override
    public boolean add(Booking booking) throws RuntimeException {
        // Double-check availability before inserting
        String checkSql = "SELECT COUNT(*) FROM bookings " +
                          "WHERE turf_id=? AND slot_id=? AND booking_date=? AND status='BOOKED'";
        String insertSql = "INSERT INTO bookings (user_id, turf_id, slot_id, booking_date, total_amount) " +
                           "VALUES (?, ?, ?, ?, ?)";
        try {
            // Start transaction — both check and insert happen atomically
            con.setAutoCommit(false);
            
            // Step 1: Check availability inside transaction
            PreparedStatement checkPs = con.prepareStatement(checkSql);
            checkPs.setInt   (1, booking.getTurfId());
            checkPs.setInt   (2, booking.getSlotId());
            checkPs.setString(3, booking.getBookingDate());
            ResultSet rs = checkPs.executeQuery();
            rs.next();
            if (rs.getInt(1) > 0) {
                con.rollback();
                con.setAutoCommit(true);
                throw new RuntimeException("SLOT_UNAVAILABLE:" + booking.getSlotId() + ":" + booking.getBookingDate());
            }
            checkPs.close();

            // Step 2: Insert booking
            PreparedStatement insertPs = con.prepareStatement(insertSql);
            insertPs.setInt   (1, booking.getUserId());
            insertPs.setInt   (2, booking.getTurfId());
            insertPs.setInt   (3, booking.getSlotId());
            insertPs.setString(4, booking.getBookingDate());
            insertPs.setDouble(5, booking.getTotalAmount());
            int rows = insertPs.executeUpdate();
            insertPs.close();

            con.commit();
            con.setAutoCommit(true);
            return rows > 0;

        } catch (RuntimeException e) {
            throw e; // re-throw our custom marker
        } catch (SQLException e) {
            try { con.rollback(); con.setAutoCommit(true); } catch (SQLException ignored) {}
            System.err.println("[BookingDAO] add() error: " + e.getMessage());
            return false;
        }
    }

    // -------------------------------------------------------
    //  UPDATE STATUS (admin: BOOKED/CANCELLED/COMPLETED)
    //  The AFTER UPDATE trigger fires automatically here
    // -------------------------------------------------------
    @Override
    public boolean update(Booking booking) {
        String sql = "UPDATE bookings SET status=? WHERE booking_id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, booking.getStatus());
            ps.setInt   (2, booking.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[BookingDAO] update() error: " + e.getMessage());
            return false;
        }
    }

    // -------------------------------------------------------
    //  CANCEL a booking (user action — sets to CANCELLED)
    // -------------------------------------------------------
    public boolean cancelBooking(int bookingId, int userId) {
        // Nested query: only cancel if booking belongs to this user and is BOOKED
        String sql = "UPDATE bookings SET status='CANCELLED' " +
                     "WHERE booking_id=? AND user_id=? AND status='BOOKED'";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            ps.setInt(2, userId);
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("[BookingDAO] cancelBooking() error: " + e.getMessage());
            return false;
        }
    }

    // -------------------------------------------------------
    //  DELETE
    // -------------------------------------------------------
    @Override
    public boolean delete(int bookingId) {
        String sql = "DELETE FROM bookings WHERE booking_id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[BookingDAO] delete() error: " + e.getMessage());
            return false;
        }
    }

    // -------------------------------------------------------
    //  GET BY ID
    // -------------------------------------------------------
    @Override
    public Booking getById(int bookingId) {
        String sql = "SELECT b.*, t.name AS turf_name, t.city, " +
                     "ts.start_time, ts.end_time, u.name AS user_name " +
                     "FROM bookings b " +
                     "JOIN turfs t      ON b.turf_id = t.turf_id " +
                     "JOIN time_slots ts ON b.slot_id = ts.slot_id " +
                     "JOIN users u       ON b.user_id = u.user_id " +
                     "WHERE b.booking_id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRowFull(rs);
        } catch (SQLException e) {
            System.err.println("[BookingDAO] getById() error: " + e.getMessage());
        }
        return null;
    }

    // -------------------------------------------------------
    //  GET USER BOOKINGS — calls Stored Procedure
    // -------------------------------------------------------
    public List<Booking> getUserBookings(int userId) throws DatabaseException {
        List<Booking> list = new ArrayList<>();
        String sql = "{CALL GetUserBookings(?)}";
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, userId);
            ResultSet rs = cs.executeQuery();
            while (rs.next()) {
                Booking b = new Booking(
                    0, userId,
                    0, 0,
                    rs.getString("booking_date"),
                    rs.getString("status"),
                    rs.getDouble("total_amount")
                );
                b.setTurfName (rs.getString("turf_name"));
                b.setCity     (rs.getString("city"));
                b.setStartTime(rs.getString("start_time"));
                b.setEndTime  (rs.getString("end_time"));
                // booking_id not returned by proc, so set via separate field
                try { b.setId(rs.getInt("booking_id")); } catch(Exception ignored){}
                list.add(b);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not fetch user bookings.", e);
        }
        return list;
    }

    // -------------------------------------------------------
    //  GET ALL BOOKINGS — calls Stored Procedure (admin)
    // -------------------------------------------------------
    public List<Booking> getAllBookings() throws DatabaseException {
        List<Booking> list = new ArrayList<>();
        String sql = "{CALL GetAllBookings()}";
        try (CallableStatement cs = con.prepareCall(sql)) {
            ResultSet rs = cs.executeQuery();
            while (rs.next()) {
                Booking b = new Booking(
                    rs.getInt   ("booking_id"),
                    0, 0, 0,
                    rs.getString("booking_date"),
                    rs.getString("status"),
                    rs.getDouble("total_amount")
                );
                b.setUserName (rs.getString("user_name"));
                b.setTurfName (rs.getString("turf_name"));
                b.setCity     (rs.getString("city"));
                b.setStartTime(rs.getString("start_time"));
                b.setEndTime  (rs.getString("end_time"));
                list.add(b);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not fetch all bookings.", e);
        }
        return list;
    }

    // -------------------------------------------------------
    //  STATS — GROUP BY + HAVING (turfs with >1 booking)
    // -------------------------------------------------------
    public void printBookingStats() {
        String sql = "SELECT t.name, COUNT(b.booking_id) AS total, " +
                     "SUM(b.total_amount) AS revenue " +
                     "FROM turfs t " +
                     "JOIN bookings b ON t.turf_id = b.turf_id " +
                     "GROUP BY t.turf_id, t.name " +
                     "HAVING COUNT(b.booking_id) >= 1 " +
                     "ORDER BY total DESC";
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\n  === Booking Statistics ===");
            System.out.printf("  %-22s %-10s %-12s%n", "Turf", "Bookings", "Revenue");
            System.out.println("  " + "-".repeat(46));
            while (rs.next()) {
                System.out.printf("  %-22s %-10d Rs.%-9.2f%n",
                    rs.getString("name"),
                    rs.getInt   ("total"),
                    rs.getDouble("revenue"));
            }
        } catch (SQLException e) {
            System.err.println("[BookingDAO] printBookingStats() error: " + e.getMessage());
        }
    }

    // -------------------------------------------------------
    //  UPCOMING BOOKINGS sorted by date (ORDER BY + DATE fn)
    // -------------------------------------------------------
    public void printUpcomingBookings() {
        String sql = "SELECT b.booking_id, u.name AS user_name, t.name AS turf_name, " +
                     "b.booking_date, ts.start_time, ts.end_time, b.status, " +
                     "DATEDIFF(b.booking_date, CURDATE()) AS days_away " +
                     "FROM bookings b " +
                     "JOIN users u       ON b.user_id = u.user_id " +
                     "JOIN turfs t       ON b.turf_id = t.turf_id " +
                     "JOIN time_slots ts ON b.slot_id = ts.slot_id " +
                     "WHERE b.booking_date >= CURDATE() AND b.status='BOOKED' " +
                     "ORDER BY b.booking_date ASC";
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\n  === Upcoming Bookings ===");
            System.out.printf("  %-5s %-15s %-18s %-12s %-8s%n",
                "ID", "User", "Turf", "Date", "Days Away");
            System.out.println("  " + "-".repeat(60));
            while (rs.next()) {
                System.out.printf("  %-5d %-15s %-18s %-12s %-8d%n",
                    rs.getInt   ("booking_id"),
                    rs.getString("user_name"),
                    rs.getString("turf_name"),
                    rs.getString("booking_date"),
                    rs.getInt   ("days_away"));
            }
        } catch (SQLException e) {
            System.err.println("[BookingDAO] printUpcomingBookings() error: " + e.getMessage());
        }
    }

    // -------------------------------------------------------
    //  SHOW BOOKING LOGS (trigger results)
    // -------------------------------------------------------
    public void printBookingLogs() {
        String sql = "SELECT * FROM booking_logs ORDER BY action_time DESC LIMIT 20";
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\n  === Booking Activity Logs (Auto-logged by Trigger) ===");
            System.out.printf("  %-6s %-10s %-12s %-22s %s%n",
                "LogID","BookingID","Action","Time","Remarks");
            System.out.println("  " + "-".repeat(72));
            while (rs.next()) {
                System.out.printf("  %-6d %-10d %-12s %-22s %s%n",
                    rs.getInt   ("log_id"),
                    rs.getInt   ("booking_id"),
                    rs.getString("action"),
                    rs.getString("action_time"),
                    rs.getString("remarks"));
            }
        } catch (SQLException e) {
            System.err.println("[BookingDAO] printBookingLogs() error: " + e.getMessage());
        }
    }

    // -------------------------------------------------------
    //  HELPER: map full JOIN row to Booking object
    // -------------------------------------------------------
    private Booking mapRowFull(ResultSet rs) throws SQLException {
        Booking b = new Booking(
            rs.getInt   ("booking_id"),
            rs.getInt   ("user_id"),
            rs.getInt   ("turf_id"),
            rs.getInt   ("slot_id"),
            rs.getString("booking_date"),
            rs.getString("status"),
            rs.getDouble("total_amount")
        );
        try { b.setTurfName (rs.getString("turf_name")); }  catch(Exception ignored){}
        try { b.setUserName (rs.getString("user_name")); }  catch(Exception ignored){}
        try { b.setStartTime(rs.getString("start_time"));}  catch(Exception ignored){}
        try { b.setEndTime  (rs.getString("end_time"));  }  catch(Exception ignored){}
        try { b.setCity     (rs.getString("city"));      }  catch(Exception ignored){}
        return b;
    }
}
