package com.mycompany.foundit;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Edits existing rows. Each update shows the current values first; pressing
 * Enter keeps a value unchanged.
 */
public final class UpdateMenu {

    private static final String FIND_LOCATION =
            "SELECT location_name FROM Location WHERE location_id = ?";

    private static final String FIND_ITEM =
            "SELECT item_name, item_description, item_category FROM Item WHERE item_id = ?";

    private static final String FIND_USER =
            "SELECT CONCAT(first_name, ' ', last_name), contact_number FROM User WHERE user_id = ?";

    private static final String FIND_REJECTION_REASON =
            "SELECT rejection_reason FROM UnverifiedRequest WHERE claim_request_id = ?";

    private static final String LOCATION =
            "UPDATE Location SET location_name = ? WHERE location_id = ?";

    private static final String ITEM =
            "UPDATE Item SET item_name = ?, item_description = ?, item_category = ? WHERE item_id = ?";

    private static final String USER_CONTACT =
            "UPDATE User SET contact_number = ? WHERE user_id = ?";

    private static final String REJECTION_REASON =
            "UPDATE UnverifiedRequest SET rejection_reason = ? WHERE claim_request_id = ?";

    private final Connection conn;
    private final Console console;

    public UpdateMenu(Connection conn, Console console) {
        this.conn = conn;
        this.console = console;
    }

    public void run() throws SQLException {
        console.printMenu("UPDATE RECORD",
                "Location name",
                "Item details (name, description, category)",
                "User contact number",
                "Rejection reason of an unverified claim");

        switch (console.readChoice("Choose: ")) {
            case 1 -> updateLocation();
            case 2 -> updateItem();
            case 3 -> updateUserContact();
            case 4 -> updateRejectionReason();
            default -> System.out.println("Invalid choice.");
        }
    }

    private void updateLocation() throws SQLException {
        int locId = console.readInt("Location ID to update: ");
        String[] current = Database.findRow(conn, FIND_LOCATION, locId);
        if (current == null) {
            System.out.println("No location with ID " + locId + " was found.");
            return;
        }

        System.out.println("Current location name: " + current[0]);
        String newName = readOrKeep("New location name", current[0]);

        try (PreparedStatement ps = conn.prepareStatement(LOCATION)) {
            ps.setString(1, newName);
            ps.setInt(2, locId);
            System.out.println(ps.executeUpdate() + " row(s) updated.");
        }
    }

    private void updateItem() throws SQLException {
        int itemId = console.readInt("Item ID to update: ");
        String[] current = Database.findRow(conn, FIND_ITEM, itemId);
        if (current == null) {
            System.out.println("No item with ID " + itemId + " was found.");
            return;
        }

        System.out.println("Current name:        " + current[0]);
        System.out.println("Current description: " + current[1]);
        System.out.println("Current category:    " + current[2]);
        String newName = readOrKeep("New item name", current[0]);
        String newDesc = readOrKeep("New description", current[1]);
        String newCat = readOrKeep("New category", current[2]);

        try (PreparedStatement ps = conn.prepareStatement(ITEM)) {
            ps.setString(1, newName);
            ps.setString(2, newDesc);
            ps.setString(3, newCat);
            ps.setInt(4, itemId);
            System.out.println(ps.executeUpdate() + " row(s) updated.");
        }
    }

    private void updateUserContact() throws SQLException {
        int userId = console.readInt("User ID to update: ");
        String[] current = Database.findRow(conn, FIND_USER, userId);
        if (current == null) {
            System.out.println("No user with ID " + userId + " was found.");
            return;
        }

        System.out.println("User: " + current[0]);
        System.out.println("Current contact number: " + current[1]);
        String newContact = readOrKeep("New contact number", current[1]);

        try (PreparedStatement ps = conn.prepareStatement(USER_CONTACT)) {
            ps.setString(1, newContact);
            ps.setInt(2, userId);
            System.out.println(ps.executeUpdate() + " row(s) updated.");
        }
    }

    private void updateRejectionReason() throws SQLException {
        int claimId = console.readInt("Claim request ID (must be an unverified request): ");
        String[] current = Database.findRow(conn, FIND_REJECTION_REASON, claimId);
        if (current == null) {
            System.out.println("No unverified claim request with ID " + claimId + " was found.");
            return;
        }

        System.out.println("Current rejection reason: " + (current[0] == null ? "(none)" : current[0]));
        String newReason = readOrKeep("New rejection reason", current[0]);

        try (PreparedStatement ps = conn.prepareStatement(REJECTION_REASON)) {
            ps.setString(1, newReason);
            ps.setInt(2, claimId);
            System.out.println(ps.executeUpdate() + " row(s) updated.");
        }
    }

    /**
     * Reads a new value; an empty answer keeps the current one.
     */
    private String readOrKeep(String label, String current) {
        String value = console.readLine(label + " (Enter to keep current): ");
        return value.isEmpty() ? current : value;
    }
}
