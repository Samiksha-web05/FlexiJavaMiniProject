package com.turf.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * UTILITY: DBConnection
 * Singleton class — only ONE connection object is ever created.
 * Demonstrates: Singleton design pattern, JDBC connection setup.
 *
 * HOW TO USE:
 *   Connection con = DBConnection.getConnection();
 */
public class DBConnection {

    // -------------------------------------------------------
    //  CHANGE THESE to match your MySQL setup
    // -------------------------------------------------------
    private static final String URL      = "jdbc:mysql://localhost:3306/turf_booking_db?useSSL=false&serverTimezone=UTC";
    private static final String USER     = "root";
    private static final String PASSWORD = "root"; // <-- your MySQL password here
    // -------------------------------------------------------

    private static Connection connection = null;

    // Private constructor — nobody can do "new DBConnection()"
    private DBConnection() {}

    /**
     * Returns the single shared Connection.
     * Creates it on first call; reuses it on subsequent calls.
     */
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                // Load the MySQL JDBC driver
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("[DB] Connection established successfully.");
            }
        } catch (ClassNotFoundException e) {
            System.err.println("[DB] MySQL Driver not found. Add mysql-connector.jar to build path.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("[DB] Connection failed: " + e.getMessage());
            e.printStackTrace();
        }
        return connection;
    }

    /**
     * Closes the connection (call this only when the application exits).
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] Connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("[DB] Error closing connection: " + e.getMessage());
        }
    }
}
