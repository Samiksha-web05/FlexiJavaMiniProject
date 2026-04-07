package com.turf.service;

import com.turf.dao.BookingDAO;
import com.turf.dao.TimeSlotDAO;
import com.turf.dao.TurfDAO;
import com.turf.dao.UserDAO;
import com.turf.exception.*;
import com.turf.model.*;

import java.util.List;

/**
 * SERVICE: BookingService
 * Sits between UI and DAO layers.
 * Contains all business logic — no SQL here, no UI here.
 * Demonstrates: Encapsulation of logic, exception handling chain,
 *               method overloading (polymorphism).
 */
public class BookingService {

    // Composition: service holds references to all DAOs
    private UserDAO      userDAO;
    private TurfDAO      turfDAO;
    private TimeSlotDAO  slotDAO;
    private BookingDAO   bookingDAO;

    public BookingService() {
        this.userDAO    = new UserDAO();
        this.turfDAO    = new TurfDAO();
        this.slotDAO    = new TimeSlotDAO();
        this.bookingDAO = new BookingDAO();
    }

    // -------------------------------------------------------
    //  USER: Register
    // -------------------------------------------------------
    public boolean registerUser(String name, String email, String phone, String password)
            throws ValidationException, TurfAppException {
        RegularUser user = new RegularUser(name, email, phone, password);
        if (!user.validate()) throw new ValidationException("name/email/phone/password");
        if (userDAO.emailExists(email)) throw new TurfAppException("Email already registered.", 2001);
        return userDAO.add(user);
    }

    // -------------------------------------------------------
    //  USER: Login
    // -------------------------------------------------------
    public User loginUser(String email, String password) throws InvalidLoginException {
        return userDAO.login(email, password);
    }

    // -------------------------------------------------------
    //  TURF: Get all active
    // -------------------------------------------------------
    public List<Turf> getAllTurfs() throws DatabaseException {
        return turfDAO.getAllActiveTurfs();
    }

    // -------------------------------------------------------
    //  TURF: Get by city
    // -------------------------------------------------------
    public List<Turf> getTurfsByCity(String city) throws DatabaseException {
        return turfDAO.getTurfsByCity(city);
    }

    // -------------------------------------------------------
    //  SLOTS: Get available slots (calls stored procedure via DAO)
    // -------------------------------------------------------
    public List<TimeSlot> getAvailableSlots(int turfId, String date) throws DatabaseException {
        return slotDAO.getAvailableSlots(turfId, date);
    }

    // -------------------------------------------------------
    //  BOOKING: Create booking
    //  Business rule: validate slot availability, calculate amount
    // -------------------------------------------------------
    public boolean createBooking(int userId, int turfId, int slotId, String date)
            throws SlotUnavailableException, TurfNotFoundException, DatabaseException, TurfAppException {

        // Step 1: Get turf (throws if not found)
        Turf turf = turfDAO.getById(turfId);
        if (turf == null) throw new TurfNotFoundException(turfId);

        // Step 2: Check availability
        if (!slotDAO.isSlotAvailable(turfId, slotId, date)) {
            throw new SlotUnavailableException(slotId, date);
        }

        // Step 3: Calculate total amount (1 hour slot = price per hour)
        double amount = turf.getPricePerHour();

        // Step 4: Create booking object and save
        Booking booking = new Booking(userId, turfId, slotId, date, amount);
        if (!booking.validate()) throw new ValidationException("booking fields");

        try {
            return bookingDAO.add(booking);
        } catch (RuntimeException e) {
            // Our DAO throws a RuntimeException with marker if slot was grabbed concurrently
            if (e.getMessage() != null && e.getMessage().startsWith("SLOT_UNAVAILABLE")) {
                throw new SlotUnavailableException(slotId, date);
            }
            throw new TurfAppException("Booking failed: " + e.getMessage());
        }
    }

    // -------------------------------------------------------
    //  BOOKING: Cancel booking
    // -------------------------------------------------------
    public boolean cancelBooking(int bookingId, int userId)
            throws BookingNotFoundException, TurfAppException {
        boolean result = bookingDAO.cancelBooking(bookingId, userId);
        if (!result) throw new BookingNotFoundException(bookingId);
        return true;
    }

    // -------------------------------------------------------
    //  BOOKING: Get user's bookings
    // -------------------------------------------------------
    public List<Booking> getMyBookings(int userId) throws DatabaseException {
        return bookingDAO.getUserBookings(userId);
    }

    // -------------------------------------------------------
    //  ADMIN: Get all bookings
    // -------------------------------------------------------
    public List<Booking> getAllBookings() throws DatabaseException {
        return bookingDAO.getAllBookings();
    }

    // -------------------------------------------------------
    //  ADMIN: Update booking status
    // -------------------------------------------------------
    public boolean updateBookingStatus(int bookingId, String newStatus) throws TurfAppException {
        Booking booking = bookingDAO.getById(bookingId);
        if (booking == null) throw new BookingNotFoundException(bookingId);
        booking.setStatus(newStatus);
        return bookingDAO.update(booking);
    }

    // -------------------------------------------------------
    //  ADMIN: Add turf
    // -------------------------------------------------------
    public boolean addTurf(String name, String city, String area, String surface,
                           double price, int capacity) throws ValidationException {
        Turf turf = new Turf(name, city, area, surface, price, capacity);
        if (!turf.validate()) throw new ValidationException("turf fields");
        return turfDAO.add(turf);
    }

    // -------------------------------------------------------
    //  ADMIN: Get all turfs (including inactive)
    // -------------------------------------------------------
    public List<Turf> getAllTurfsAdmin() throws DatabaseException {
        return turfDAO.getAllTurfs();
    }

    // -------------------------------------------------------
    //  ADMIN: Add time slot
    // -------------------------------------------------------
    public boolean addTimeSlot(int turfId, String startTime, String endTime) throws ValidationException {
        TimeSlot slot = new TimeSlot(turfId, startTime, endTime);
        if (!slot.validate()) throw new ValidationException("slot fields");
        return slotDAO.add(slot);
    }

    // -------------------------------------------------------
    //  ADMIN: Delete slot
    // -------------------------------------------------------
    public boolean deleteSlot(int slotId) {
        return slotDAO.delete(slotId);
    }

    // -------------------------------------------------------
    //  ADMIN: Get turf revenue (calls MySQL Function)
    // -------------------------------------------------------
    public double getTurfRevenue(int turfId) {
        return turfDAO.getRevenue(turfId);
    }

    // -------------------------------------------------------
    //  REPORTS (wrap DAO report methods)
    // -------------------------------------------------------
    public void showBookingStats()   { bookingDAO.printBookingStats(); }
    public void showTurfRankings()   { turfDAO.printTurfRankings(); }
    public void showUpcomingBookings(){ bookingDAO.printUpcomingBookings(); }
    public void showBookingLogs()    { bookingDAO.printBookingLogs(); }

    // -------------------------------------------------------
    //  Expose DAO for direct display use in UI
    // -------------------------------------------------------
    public List<TimeSlot> getSlotsByTurf(int turfId) throws DatabaseException {
        return slotDAO.getSlotsByTurf(turfId);
    }

    public User getUserById(int userId) {
        return userDAO.getById(userId);
    }

    public List<User> getAllUsers() throws DatabaseException {
        return userDAO.getAllUsers();
    }
}
