package com.mycompany.foundit;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

/**
 * Opens the FoundIt connection and cleans up failed transactions.
 */
public final class Database {

    private static final String URL = "jdbc:mysql://localhost:3306/foundit_db";
    private static final String USER = "root";

    private Database() {
    }

    /**
     * Asks for the password and returns a connection, or {@code null} when the attempt fails.
     */
    public static Connection connect(Scanner in) {
        System.out.print("Database password for " + USER + ": ");
        String password = in.nextLine();

        System.out.println("Connecting to database...");
        try {
            Connection conn = DriverManager.getConnection(URL, USER, password);
            System.out.println("Database connected successfully!");
            return conn;
        } catch (SQLException e) {
            System.out.println("Connection failed!");
            System.out.println(e.getMessage());
            return null;
        }
    }

    /**
     * Runs a lookup that takes one ID parameter and returns the first row's columns as strings,
     * or {@code null} when no row matches. Used to show a record before updating or deleting it.
     */
    public static String[] findRow(Connection conn, String sql, int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                int cols = rs.getMetaData().getColumnCount();
                String[] row = new String[cols];
                for (int c = 1; c <= cols; c++) {
                    row[c - 1] = rs.getString(c);
                }
                return row;
            }
        }
    }

    /**
     * Turns the MySQL errors a user can trigger into plain messages instead of raw driver text.
     */
    public static String friendlyMessage(SQLException e) {
        String state = e.getSQLState();
        if (state != null && state.startsWith("08")) {
            return "Lost the connection to the database. Please restart the program.";
        }

        return switch (e.getErrorCode()) {
            case 1062 -> "That record already exists. " + duplicateValue(e.getMessage())
                    + "Duplicate values are not allowed.";
            case 1451, 1217 -> "This record cannot be deleted because other records still use it "
                    + "(foreign key). Delete those records first.";
            case 1452, 1216 -> "One of the IDs you entered does not exist (foreign key).";
            case 1406 -> "One of the values is too long for its field.";
            case 1048 -> "A required field was left empty.";
            case 3819 -> "One of the values is not allowed by the database rules (CHECK constraint).";
            default -> "Database error: " + e.getMessage();
        };
    }

    private static String duplicateValue(String message) {
        // MySQL format: Duplicate entry 'value' for key 'table.constraint'
        if (message != null && message.startsWith("Duplicate entry '")) {
            int end = message.indexOf("' for key");
            if (end > 17) {
                return "('" + message.substring(17, end) + "' is already taken.) ";
            }
        }
        return "";
    }

    public static void rollbackIfNeeded(Connection conn) {
        try {
            if (!conn.getAutoCommit()) {
                conn.rollback();
                conn.setAutoCommit(true);
                System.out.println("Changes were rolled back.");
            }
        } catch (SQLException e) {
            System.out.println("Rollback failed: " + e.getMessage());
        }
    }
}
