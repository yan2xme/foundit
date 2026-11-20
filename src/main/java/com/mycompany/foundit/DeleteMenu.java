package com.mycompany.foundit;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Removes rows, deleting child tables first inside one transaction.
 * Each delete shows the record and asks for confirmation first.
 */
public final class DeleteMenu {

    private static final String FIND_ITEM_PHOTO =
            "SELECT CONCAT(photo_url, ' (item ', item_id, ')') FROM ItemPhoto WHERE item_photo_id = ?";

    private static final String FIND_CLAIM_REQUEST =
            "SELECT CONCAT(i.item_name, ' - ', c.request_type, ' by ', u.first_name, ' ', u.last_name) "
            + "FROM ClaimRequest c JOIN Item i ON i.item_id = c.item_id "
            + "JOIN User u ON u.user_id = c.claimant_id WHERE c.claim_request_id = ?";

    private static final String FIND_ITEM =
            "SELECT CONCAT(item_name, ' (', item_type, ')') FROM Item WHERE item_id = ?";

    private static final String FIND_LOCATION =
            "SELECT location_name FROM Location WHERE location_id = ?";

    private static final String ITEM_PHOTO = "DELETE FROM ItemPhoto WHERE item_photo_id = ?";

    private static final String PHOTOS_OF_ITEM = "DELETE FROM ItemPhoto WHERE item_id = ?";

    private static final String VERIFIED_REQUEST = "DELETE FROM VerifiedRequest WHERE claim_request_id = ?";

    private static final String UNVERIFIED_REQUEST = "DELETE FROM UnverifiedRequest WHERE claim_request_id = ?";

    private static final String CLAIM_REQUEST = "DELETE FROM ClaimRequest WHERE claim_request_id = ?";

    private static final String ITEM = "DELETE FROM Item WHERE item_id = ?";

    private static final String FOUND_ITEM = "DELETE FROM FoundItem WHERE item_id = ?";

    private static final String LOST_ITEM = "DELETE FROM LostItem WHERE item_id = ?";

    private static final String LOCATION = "DELETE FROM Location WHERE location_id = ?";

    private final Connection conn;
    private final Console console;

    public DeleteMenu(Connection conn, Console console) {
        this.conn = conn;
        this.console = console;
    }

    public void run() throws SQLException {
        console.printMenu("DELETE RECORD",
                "Item photo",
                "Claim request",
                "Item (only if it has no claim requests)",
                "Location (only if no item uses it)");

        switch (console.readChoice("Choose: ")) {
            case 1 -> deleteItemPhoto();
            case 2 -> deleteClaimRequest();
            case 3 -> deleteItem();
            case 4 -> deleteLocation();
            default -> System.out.println("Invalid choice.");
        }
    }

    private void deleteItemPhoto() throws SQLException {
        int photoId = console.readInt("Item photo ID to delete: ");
        if (!confirmDelete(FIND_ITEM_PHOTO, photoId, "Item photo")) {
            return;
        }

        System.out.println(delete(ITEM_PHOTO, photoId) + " row(s) deleted.");
    }

    private void deleteClaimRequest() throws SQLException {
        int claimId = console.readInt("Claim request ID to delete: ");
        if (!confirmDelete(FIND_CLAIM_REQUEST, claimId, "Claim request")) {
            return;
        }

        conn.setAutoCommit(false);

        delete(VERIFIED_REQUEST, claimId);
        delete(UNVERIFIED_REQUEST, claimId);
        int rows = delete(CLAIM_REQUEST, claimId);

        conn.commit();
        conn.setAutoCommit(true);
        System.out.println(rows + " claim request(s) deleted.");
    }

    private void deleteItem() throws SQLException {
        int itemId = console.readInt("Item ID to delete: ");
        if (!confirmDelete(FIND_ITEM, itemId, "Item")) {
            return;
        }

        // Whatever a claim request still references makes the last delete
        // fail, which rolls the whole thing back.
        conn.setAutoCommit(false);

        delete(PHOTOS_OF_ITEM, itemId);
        delete(FOUND_ITEM, itemId);
        delete(LOST_ITEM, itemId);
        int rows = delete(ITEM, itemId);

        conn.commit();
        conn.setAutoCommit(true);
        System.out.println(rows + " item(s) deleted.");
    }

    private void deleteLocation() throws SQLException {
        int locId = console.readInt("Location ID to delete: ");
        if (!confirmDelete(FIND_LOCATION, locId, "Location")) {
            return;
        }

        System.out.println(delete(LOCATION, locId) + " row(s) deleted.");
    }

    /**
     * Shows the record and asks the user to confirm. Returns false when the ID
     * does not exist or the user answers N.
     */
    private boolean confirmDelete(String findSql, int id, String label) throws SQLException {
        String[] row = Database.findRow(conn, findSql, id);
        if (row == null) {
            System.out.println("No " + label.toLowerCase() + " with ID " + id + " was found.");
            return false;
        }

        System.out.println(label + ": " + row[0]);
        if (!console.confirm("Are you sure you want to delete this record? (Y/N): ")) {
            System.out.println("Delete cancelled.");
            return false;
        }
        return true;
    }

    private int delete(String sql, int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }
}
