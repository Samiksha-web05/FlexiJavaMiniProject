package com.turf;

import com.turf.exception.*;
import com.turf.ui.*;
import com.turf.model.*;
import com.turf.service.BookingService;

import java.util.Scanner;

/**
 * UI: MainMenu
 * The very first screen — login or register.
 * Routes to UserMenu or AdminMenu based on role.
 * Demonstrates: Exception handling at UI level, polymorphism (User vs Admin).
 */
public class Main {

    private BookingService service;
    private Scanner        sc;

    public Main(BookingService service, Scanner sc) {
        this.service = service;
        this.sc      = sc;
    }

    public void show() {
        boolean running = true;
        while (running) {
            printWelcome();
            System.out.println("  1. Login");
            System.out.println("  2. Register as New User");
            System.out.println("  3. Exit");
            System.out.print("\n  Enter choice: ");

            int choice = readInt();
            switch (choice) {
                case 1: handleLogin();    break;
                case 2: handleRegister(); break;
                case 3: running = false;  break;
                default: System.out.println("  [!] Invalid choice.");
            }
        }
        System.out.println("\n  Thank you for using Turf Booking System. Goodbye!\n");
    }

    // -------------------------------------------------------
    //  Login — catches InvalidLoginException
    // -------------------------------------------------------
    private void handleLogin() {
        printHeader("LOGIN");
        System.out.print("  Email    : ");
        String email = sc.nextLine().trim();
        System.out.print("  Password : ");
        String password = sc.nextLine().trim();

        try {
            User user = service.loginUser(email, password);
            System.out.println("\n  [SUCCESS] Welcome back, " + user.getName() + "! (Role: " + user.getRole() + ")");

            // Route based on role — polymorphism in action
            if ("ADMIN".equals(user.getRole())) {
                user.display(); // calls Admin.display() — overridden version
                new AdminMenu(service, sc, user).show();
            } else {
                user.display(); // calls RegularUser.display() — overridden version
                new UserMenu(service, sc, user).show();
            }

        } catch (InvalidLoginException e) {
            // Custom exception caught and shown cleanly
            System.out.println("\n  [!] " + e.getMessage()
                + " (Error Code: " + e.getErrorCode() + ")");
        }
    }

    // -------------------------------------------------------
    //  Register — catches ValidationException, TurfAppException
    // -------------------------------------------------------
    private void handleRegister() {
        printHeader("REGISTER");
        System.out.print("  Full Name : "); String name     = sc.nextLine().trim();
        System.out.print("  Email     : "); String email    = sc.nextLine().trim();
        System.out.print("  Phone     : "); String phone    = sc.nextLine().trim();
        System.out.print("  Password  : "); String password = sc.nextLine().trim();

        try {
            boolean ok = service.registerUser(name, email, phone, password);
            if (ok) {
                System.out.println("\n  [SUCCESS] Registration successful! You can now login.");
            } else {
                System.out.println("\n  [!] Registration failed. Please try again.");
            }
        } catch (ValidationException e) {
            System.out.println("\n  [!] " + e.getMessage());
        } catch (TurfAppException e) {
            System.out.println("\n  [!] " + e.getMessage());
        }
    }

    // -------------------------------------------------------
    //  Helpers
    // -------------------------------------------------------
    private void printWelcome() {
        System.out.println("\n");
        System.out.println("  ████████╗██╗   ██╗██████╗ ███████╗");
        System.out.println("     ██╔══╝██║   ██║██╔══██╗██╔════╝");
        System.out.println("     ██║   ██║   ██║██████╔╝█████╗  ");
        System.out.println("     ██║   ██║   ██║██╔══██╗██╔══╝  ");
        System.out.println("     ██║   ╚██████╔╝██║  ██║██║     ");
        System.out.println("     ╚═╝    ╚═════╝ ╚═╝  ╚═╝╚═╝     ");
        System.out.println("     BOOKING MANAGEMENT SYSTEM v1.0");
        System.out.println("  ════════════════════════════════════");
    }

    private void printHeader(String title) {
        System.out.println("\n  ╔══════════════════════════════════════╗");
        System.out.printf ("  ║  %-36s║%n", title);
        System.out.println("  ╚══════════════════════════════════════╝");
    }

    private int readInt() {
        try { return Integer.parseInt(sc.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }
}
