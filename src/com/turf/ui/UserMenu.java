package com.turf.ui;

import com.turf.exception.*;
import com.turf.model.*;
import com.turf.service.BookingService;

import java.util.List;
import java.util.Scanner;

/**
 * UI: UserMenu
 * All screens a logged-in regular user sees.
 * Demonstrates: Exception handling with try-catch, Scanner input,
 *               polymorphism (calls display() on Turf, Booking, TimeSlot).
 */
public class UserMenu {

    private BookingService service;
    private Scanner        sc;
    private User           loggedInUser;

    public UserMenu(BookingService service, Scanner sc, User loggedInUser) {
        this.service      = service;
        this.sc           = sc;
        this.loggedInUser = loggedInUser;
    }

    // -------------------------------------------------------
    //  Main user menu loop
    // -------------------------------------------------------
    public void show() {
        boolean running = true;
        while (running) {
            printHeader("USER MENU — Welcome, " + loggedInUser.getName());
            System.out.println("  1. Browse All Turfs");
            System.out.println("  2. Search Turfs by City");
            System.out.println("  3. Check Available Slots & Book");
            System.out.println("  4. My Bookings");
            System.out.println("  5. Cancel a Booking");
            System.out.println("  6. Logout");
            System.out.print("\n  Enter choice: ");

            int choice = readInt();
            switch (choice) {
                case 1: browseAllTurfs();        break;
                case 2: searchByCity();          break;
                case 3: checkAndBook();          break;
                case 4: viewMyBookings();        break;
                case 5: cancelMyBooking();       break;
                case 6: running = false;         break;
                default: System.out.println("  [!] Invalid option. Try again.");
            }
        }
        System.out.println("\n  Logged out. Goodbye, " + loggedInUser.getName() + "!");
    }

    // -------------------------------------------------------
    //  1. Browse all active turfs
    // -------------------------------------------------------
    private void browseAllTurfs() {
        printHeader("ALL AVAILABLE TURFS");
        try {
            List<Turf> turfs = service.getAllTurfs();
            if (turfs.isEmpty()) {
                System.out.println("  No turfs available right now.");
                return;
            }
            System.out.printf("  %-4s %-20s %-12s %-14s %-16s %s%n",
                "ID", "Name", "City", "Area", "Surface", "Price/Hr");
            System.out.println("  " + "-".repeat(76));
            for (Turf t : turfs) t.display(); // polymorphism — calls Turf.display()
        } catch (DatabaseException e) {
            System.out.println("  [ERROR] " + e.getMessage());
        }
        pause();
    }

    // -------------------------------------------------------
    //  2. Search by city
    // -------------------------------------------------------
    private void searchByCity() {
        printHeader("SEARCH TURFS BY CITY");
        System.out.print("  Enter city name: ");
        String city = sc.nextLine().trim();
        try {
            List<Turf> turfs = service.getTurfsByCity(city);
            if (turfs.isEmpty()) {
                System.out.println("  No turfs found in: " + city);
            } else {
                System.out.printf("  %-4s %-20s %-12s %-14s %-16s %s%n",
                    "ID", "Name", "City", "Area", "Surface", "Price/Hr");
                System.out.println("  " + "-".repeat(76));
                for (Turf t : turfs) t.display();
            }
        } catch (DatabaseException e) {
            System.out.println("  [ERROR] " + e.getMessage());
        }
        pause();
    }

    // -------------------------------------------------------
    //  3. Check available slots and book
    // -------------------------------------------------------
    private void checkAndBook() {
        printHeader("BOOK A SLOT");

        // Step 1: Show turfs
        try {
            List<Turf> turfs = service.getAllTurfs();
            if (turfs.isEmpty()) { System.out.println("  No turfs available."); return; }

            System.out.printf("  %-4s %-20s %-12s %s%n", "ID", "Name", "City", "Price/Hr");
            System.out.println("  " + "-".repeat(50));
            for (Turf t : turfs) t.display();

        } catch (DatabaseException e) {
            System.out.println("  [ERROR] " + e.getMessage()); return;
        }

        // Step 2: Pick turf
        System.out.print("\n  Enter Turf ID: ");
        int turfId = readInt();

        // Step 3: Enter date
        System.out.print("  Enter date (YYYY-MM-DD): ");
        String date = sc.nextLine().trim();
        if (!isValidDate(date)) {
            System.out.println("  [!] Invalid date format. Use YYYY-MM-DD.");
            return;
        }

        // Step 4: Show available slots (calls stored procedure via service)
        try {
            List<TimeSlot> slots = service.getAvailableSlots(turfId, date);
            if (slots.isEmpty()) {
                System.out.println("\n  [!] No available slots for this turf on " + date);
                pause(); return;
            }
            System.out.println("\n  Available Slots on " + date + ":");
            System.out.printf("  %-8s %-12s %-12s %s%n", "Slot ID", "Start", "End", "Price");
            System.out.println("  " + "-".repeat(44));
            for (TimeSlot s : slots) s.display(); // polymorphism — calls TimeSlot.display()

        } catch (DatabaseException e) {
            System.out.println("  [ERROR] " + e.getMessage()); return;
        }

        // Step 5: Pick slot
        System.out.print("\n  Enter Slot ID to book: ");
        int slotId = readInt();

        // Step 6: Confirm and create booking
        System.out.print("  Confirm booking? (yes/no): ");
        String confirm = sc.nextLine().trim();
        if (!confirm.equalsIgnoreCase("yes")) {
            System.out.println("  Booking cancelled by user."); return;
        }

        // Step 7: Call service — all exceptions handled here
        try {
            boolean success = service.createBooking(loggedInUser.getId(), turfId, slotId, date);
            if (success) {
                System.out.println("\n  [SUCCESS] Booking confirmed!");
                System.out.println("  A log entry has been auto-created by the database trigger.");
            } else {
                System.out.println("  [!] Booking failed. Please try again.");
            }
        } catch (SlotUnavailableException e) {
            System.out.println("\n  [!] " + e.getMessage());
        } catch (TurfNotFoundException e) {
            System.out.println("\n  [!] " + e.getMessage());
        } catch (ValidationException e) {
            System.out.println("\n  [!] " + e.getMessage());
        } catch (TurfAppException e) {
            System.out.println("\n  [!] " + e.getMessage());
        }
        pause();
    }

    // -------------------------------------------------------
    //  4. View my bookings (calls stored procedure)
    // -------------------------------------------------------
    private void viewMyBookings() {
        printHeader("MY BOOKINGS");
        try {
            List<Booking> bookings = service.getMyBookings(loggedInUser.getId());
            if (bookings.isEmpty()) {
                System.out.println("  You have no bookings yet.");
            } else {
                for (Booking b : bookings) b.display(); // polymorphism
            }
        } catch (DatabaseException e) {
            System.out.println("  [ERROR] " + e.getMessage());
        }
        pause();
    }

    // -------------------------------------------------------
    //  5. Cancel a booking
    // -------------------------------------------------------
    private void cancelMyBooking() {
        printHeader("CANCEL A BOOKING");
        viewMyBookings(); // show first

        System.out.print("  Enter Booking ID to cancel (0 to go back): ");
        int bookingId = readInt();
        if (bookingId == 0) return;

        System.out.print("  Are you sure you want to cancel booking #" + bookingId + "? (yes/no): ");
        String confirm = sc.nextLine().trim();
        if (!confirm.equalsIgnoreCase("yes")) {
            System.out.println("  Cancellation aborted."); return;
        }

        try {
            boolean result = service.cancelBooking(bookingId, loggedInUser.getId());
            if (result) {
                System.out.println("  [SUCCESS] Booking #" + bookingId + " cancelled.");
                System.out.println("  Cancellation has been logged by the database trigger.");
            }
        } catch (BookingNotFoundException e) {
            System.out.println("  [!] " + e.getMessage());
        } catch (TurfAppException e) {
            System.out.println("  [!] " + e.getMessage());
        }
        pause();
    }

    // -------------------------------------------------------
    //  Helpers
    // -------------------------------------------------------
    private void printHeader(String title) {
        System.out.println("\n  ╔══════════════════════════════════════════╗");
        System.out.printf ("  ║  %-42s║%n", title);
        System.out.println("  ╚══════════════════════════════════════════╝");
    }

    private int readInt() {
        try {
            int val = Integer.parseInt(sc.nextLine().trim());
            return val;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private boolean isValidDate(String date) {
        return date.matches("\\d{4}-\\d{2}-\\d{2}");
    }

    private void pause() {
        System.out.print("\n  Press ENTER to continue...");
        sc.nextLine();
    }
}
