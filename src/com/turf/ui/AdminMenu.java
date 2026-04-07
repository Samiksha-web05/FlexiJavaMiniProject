package com.turf.ui;

import com.turf.exception.*;
import com.turf.model.*;
import com.turf.service.BookingService;

import java.util.List;
import java.util.Scanner;

/**
 * UI: AdminMenu
 * All screens available to an Admin user.
 * Demonstrates: Exception handling, polymorphism (display()),
 *               Admin-specific methods (manageBooking).
 */
public class AdminMenu {

    private BookingService service;
    private Scanner        sc;
    private Admin          admin;

    public AdminMenu(BookingService service, Scanner sc, User loggedInUser) {
        this.service = service;
        this.sc      = sc;
        // Downcast to Admin — safe because login verified role = ADMIN
        this.admin   = (Admin) loggedInUser;
    }

    // -------------------------------------------------------
    //  Main admin menu loop
    // -------------------------------------------------------
    public void show() {
        boolean running = true;
        while (running) {
            printHeader("ADMIN PANEL — " + admin.getName());
            System.out.println("  --- TURF MANAGEMENT ---");
            System.out.println("  1.  View All Turfs");
            System.out.println("  2.  Add New Turf");
            System.out.println("  3.  Add Time Slot to Turf");
            System.out.println("  4.  Delete a Time Slot");
            System.out.println("  --- BOOKING MANAGEMENT ---");
            System.out.println("  5.  View All Bookings");
            System.out.println("  6.  Update Booking Status");
            System.out.println("  7.  View Upcoming Bookings");
            System.out.println("  8.  View Booking Activity Logs (Triggers)");
            System.out.println("  --- REPORTS ---");
            System.out.println("  9.  Booking Statistics (GROUP BY + HAVING)");
            System.out.println("  10. Turf Popularity Rankings (Window Function)");
            System.out.println("  11. View Turf Revenue (MySQL Function)");
            System.out.println("  12. View All Users");
            System.out.println("  --- SYSTEM ---");
            System.out.println("  0.  Logout");
            System.out.print("\n  Enter choice: ");

            int choice = readInt();
            switch (choice) {
                case 1:  viewAllTurfs();          break;
                case 2:  addTurf();               break;
                case 3:  addTimeSlot();           break;
                case 4:  deleteTimeSlot();        break;
                case 5:  viewAllBookings();       break;
                case 6:  updateBookingStatus();   break;
                case 7:  viewUpcomingBookings();  break;
                case 8:  viewBookingLogs();       break;
                case 9:  viewBookingStats();      break;
                case 10: viewTurfRankings();      break;
                case 11: viewTurfRevenue();       break;
                case 12: viewAllUsers();          break;
                case 0:  running = false;         break;
                default: System.out.println("  [!] Invalid option.");
            }
        }
        System.out.println("\n  Admin logged out. Goodbye!");
    }

    // -------------------------------------------------------
    //  1. View all turfs (including inactive)
    // -------------------------------------------------------
    private void viewAllTurfs() {
        printHeader("ALL TURFS");
        try {
            List<Turf> turfs = service.getAllTurfsAdmin();
            if (turfs.isEmpty()) { System.out.println("  No turfs found."); pause(); return; }
            System.out.printf("  %-4s %-20s %-12s %-14s %-16s %-10s %s%n",
                "ID", "Name", "City", "Area", "Surface", "Price/Hr", "Status");
            System.out.println("  " + "-".repeat(84));
            for (Turf t : turfs) {
                System.out.printf("  %-4d %-20s %-12s %-14s %-16s Rs.%-7.2f %s%n",
                    t.getId(), t.getName(), t.getCity(), t.getArea(),
                    t.getSurfaceType(), t.getPricePerHour(), t.getStatus());
            }
        } catch (DatabaseException e) {
            System.out.println("  [ERROR] " + e.getMessage());
        }
        pause();
    }

    // -------------------------------------------------------
    //  2. Add new turf
    // -------------------------------------------------------
    private void addTurf() {
        printHeader("ADD NEW TURF");
        try {
            System.out.print("  Turf Name      : "); String name    = sc.nextLine().trim();
            System.out.print("  City           : "); String city    = sc.nextLine().trim();
            System.out.print("  Area           : "); String area    = sc.nextLine().trim();
            System.out.print("  Surface Type   : "); String surface = sc.nextLine().trim();
            System.out.print("  Price per Hour : "); double price   = readDouble();
            System.out.print("  Capacity       : "); int    cap     = readInt();

            boolean ok = service.addTurf(name, city, area, surface, price, cap);
            System.out.println(ok
                ? "  [SUCCESS] Turf '" + name + "' added successfully!"
                : "  [!] Failed to add turf.");
        } catch (ValidationException e) {
            System.out.println("  [!] " + e.getMessage());
        }
        pause();
    }

    // -------------------------------------------------------
    //  3. Add time slot to a turf
    // -------------------------------------------------------
    private void addTimeSlot() {
        printHeader("ADD TIME SLOT");
        try {
            viewAllTurfs();
            System.out.print("  Enter Turf ID  : "); int turfId = readInt();
            System.out.print("  Start Time (HH:MM:SS) : "); String start = sc.nextLine().trim();
            System.out.print("  End Time   (HH:MM:SS) : "); String end   = sc.nextLine().trim();

            boolean ok = service.addTimeSlot(turfId, start, end);
            System.out.println(ok
                ? "  [SUCCESS] Time slot " + start + " - " + end + " added."
                : "  [!] Failed to add slot.");
        } catch (ValidationException e) {
            System.out.println("  [!] " + e.getMessage());
        }
        pause();
    }

    // -------------------------------------------------------
    //  4. Delete a time slot
    // -------------------------------------------------------
    private void deleteTimeSlot() {
        printHeader("DELETE TIME SLOT");
        System.out.print("  Enter Turf ID to see its slots: "); int turfId = readInt();
        try {
            List<TimeSlot> slots = service.getSlotsByTurf(turfId);
            if (slots.isEmpty()) { System.out.println("  No slots found for this turf."); pause(); return; }
            System.out.printf("  %-8s %-14s %s%n", "Slot ID", "Start", "End");
            System.out.println("  " + "-".repeat(36));
            for (TimeSlot s : slots)
                System.out.printf("  %-8d %-14s %s%n", s.getId(), s.getStartTime(), s.getEndTime());

            System.out.print("\n  Enter Slot ID to delete: "); int slotId = readInt();
            boolean ok = service.deleteSlot(slotId);
            System.out.println(ok ? "  [SUCCESS] Slot deleted." : "  [!] Deletion failed.");
        } catch (DatabaseException e) {
            System.out.println("  [ERROR] " + e.getMessage());
        }
        pause();
    }

    // -------------------------------------------------------
    //  5. View all bookings
    // -------------------------------------------------------
    private void viewAllBookings() {
        printHeader("ALL BOOKINGS");
        try {
            List<Booking> bookings = service.getAllBookings();
            if (bookings.isEmpty()) { System.out.println("  No bookings found."); pause(); return; }
            for (Booking b : bookings) b.display(); // polymorphism
        } catch (DatabaseException e) {
            System.out.println("  [ERROR] " + e.getMessage());
        }
        pause();
    }

    // -------------------------------------------------------
    //  6. Update booking status
    // -------------------------------------------------------
    private void updateBookingStatus() {
        printHeader("UPDATE BOOKING STATUS");
        System.out.print("  Enter Booking ID : "); int bookingId = readInt();
        System.out.println("  New Status Options: BOOKED / CANCELLED / COMPLETED");
        System.out.print("  Enter new status : "); String status = sc.nextLine().trim().toUpperCase();

        if (!status.equals("BOOKED") && !status.equals("CANCELLED") && !status.equals("COMPLETED")) {
            System.out.println("  [!] Invalid status. Must be BOOKED, CANCELLED, or COMPLETED.");
            pause(); return;
        }

        // Demonstrate Admin-specific method (polymorphism)
        admin.manageBooking(bookingId, status);

        try {
            boolean ok = service.updateBookingStatus(bookingId, status);
            System.out.println(ok
                ? "  [SUCCESS] Booking #" + bookingId + " updated to: " + status
                    + "\n  (Trigger will log this change automatically)"
                : "  [!] Update failed.");
        } catch (BookingNotFoundException e) {
            System.out.println("  [!] " + e.getMessage());
        } catch (TurfAppException e) {
            System.out.println("  [!] " + e.getMessage());
        }
        pause();
    }

    // -------------------------------------------------------
    //  7. Upcoming bookings (ORDER BY + DATEDIFF SQL function)
    // -------------------------------------------------------
    private void viewUpcomingBookings() {
        printHeader("UPCOMING BOOKINGS");
        service.showUpcomingBookings();
        pause();
    }

    // -------------------------------------------------------
    //  8. Booking logs (proof of TRIGGER working)
    // -------------------------------------------------------
    private void viewBookingLogs() {
        printHeader("BOOKING ACTIVITY LOGS  [Auto-created by Database Triggers]");
        service.showBookingLogs();
        pause();
    }

    // -------------------------------------------------------
    //  9. Booking statistics (GROUP BY + HAVING)
    // -------------------------------------------------------
    private void viewBookingStats() {
        printHeader("BOOKING STATISTICS  [GROUP BY + HAVING]");
        service.showBookingStats();
        pause();
    }

    // -------------------------------------------------------
    //  10. Turf popularity rankings (Window Function: RANK OVER)
    // -------------------------------------------------------
    private void viewTurfRankings() {
        printHeader("TURF POPULARITY RANKINGS  [RANK() OVER Window Function]");
        service.showTurfRankings();
        pause();
    }

    // -------------------------------------------------------
    //  11. Turf revenue (calls MySQL FUNCTION CalculateRevenue)
    // -------------------------------------------------------
    private void viewTurfRevenue() {
        printHeader("TURF REVENUE  [MySQL Function: CalculateRevenue()]");
        try {
            List<Turf> turfs = service.getAllTurfsAdmin();
            System.out.printf("  %-4s %-20s %s%n", "ID", "Turf Name", "Revenue (Completed Bookings)");
            System.out.println("  " + "-".repeat(50));
            for (Turf t : turfs) {
                double rev = service.getTurfRevenue(t.getId());
                System.out.printf("  %-4d %-20s Rs. %.2f%n", t.getId(), t.getName(), rev);
            }
        } catch (DatabaseException e) {
            System.out.println("  [ERROR] " + e.getMessage());
        }
        pause();
    }

    // -------------------------------------------------------
    //  12. View all users
    // -------------------------------------------------------
    private void viewAllUsers() {
        printHeader("ALL REGISTERED USERS");
        try {
            List<User> users = service.getAllUsers();
            System.out.printf("  %-4s %-20s %-25s %-12s %s%n",
                "ID", "Name", "Email", "Phone", "Role");
            System.out.println("  " + "-".repeat(68));
            for (User u : users) {
                System.out.printf("  %-4d %-20s %-25s %-12s %s%n",
                    u.getId(), u.getName(), u.getEmail(), u.getPhone(), u.getRole());
            }
        } catch (DatabaseException e) {
            System.out.println("  [ERROR] " + e.getMessage());
        }
        pause();
    }

    // -------------------------------------------------------
    //  Helpers
    // -------------------------------------------------------
    private void printHeader(String title) {
        System.out.println("\n  ╔══════════════════════════════════════════════╗");
        System.out.printf ("  ║  %-44s║%n", title);
        System.out.println("  ╚══════════════════════════════════════════════╝");
    }

    private int readInt() {
        try { return Integer.parseInt(sc.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }

    private double readDouble() {
        try { return Double.parseDouble(sc.nextLine().trim()); }
        catch (NumberFormatException e) { return 0.0; }
    }

    private void pause() {
        System.out.print("\n  Press ENTER to continue...");
        sc.nextLine();
    }
}
