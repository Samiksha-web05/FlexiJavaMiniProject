package com.turf;

import com.turf.service.BookingService;
import com.turf.swing.components.AppTheme;
import com.turf.swing.panels.LoginFrame;
import com.turf.util.DBConnection;

import javax.swing.*;

/**
 * MAIN — Launches the Swing GUI.
 * The old console UI (MainMenu, UserMenu, AdminMenu) is replaced by
 * LoginFrame → UserDashboard / AdminDashboard.
 */
public class MainUi {

    public static void main(String[] args) {
        // Apply global dark theme before any window opens
        AppTheme.apply();

        // Test DB on startup — show GUI error if it fails
        if (DBConnection.getConnection() == null) {
            JOptionPane.showMessageDialog(null,
                "Cannot connect to the database.\n\n"
              + "Please check:\n"
              + "  1. MySQL server is running\n"
              + "  2. Password is correct in DBConnection.java\n"
              + "  3. turf_booking_db exists (run schema.sql first)",
                "Database Connection Failed",
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        BookingService service = new BookingService();

        // Always launch Swing on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> new LoginFrame(service));
    }
}
