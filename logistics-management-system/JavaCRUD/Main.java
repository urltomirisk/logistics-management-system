package org.example;

import java.sql.*;
import java.time.LocalDate;

public class Main {

    // =====================================================
    // DATABASE CONNECTION
    // =====================================================

    private static final String URL =
            "jdbc:postgresql://localhost:54321/log";

    private static final String USER =
            "postgres";

    private static final String PASSWORD =
            "54321";

    // =====================================================
    // MAIN
    // =====================================================

    public static void main(String[] args) {

        try (Connection conn =
                     DriverManager.getConnection(URL, USER, PASSWORD)) {

            System.out.println("Connected to PostgreSQL database!\n");

            // =====================================================
            // CREATE TEST SHIPMENT
            // =====================================================

            LocalDate createdDate =
                    LocalDate.parse("2026-05-11");

            LocalDate estimatedDate =
                    LocalDate.parse("2026-05-15");

            // UNIQUE tracking number using current time
            String tracking =
                    "TRK" + System.currentTimeMillis();

            int insertedId = insertShipment(
                    conn,
                    tracking,
                    "Electronics and gaming laptops",
                    3200,
                    "180x120x150 cm",
                    "pending",
                    "Almaty Warehouse",
                    "Astana Delivery Center",
                    createdDate,
                    estimatedDate,
                    2,
                    1,
                    1,
                    1,
                    1
            );

            // =====================================================
            // READ ALL
            // =====================================================

            System.out.println("\n========== READ ALL ==========\n");

            readAllShipments(conn);

            // =====================================================
            // READ BY ID
            // =====================================================

            System.out.println("\n========== READ BY ID ==========\n");

            readShipmentById(conn, insertedId);

            // =====================================================
            // UPDATE
            // =====================================================

            System.out.println("\n========== UPDATE ==========\n");

            updateShipment(
                    conn,
                    insertedId,
                    "delivered",
                    "Updated electronics shipment"
            );

            // =====================================================
            // READ AFTER UPDATE
            // =====================================================

            System.out.println("\n========== AFTER UPDATE ==========\n");

            readShipmentById(conn, insertedId);

            // =====================================================
            // DELETE
            // =====================================================

            System.out.println("\n========== DELETE ==========\n");

            deleteShipment(conn, insertedId);

            // =====================================================
            // READ AFTER DELETE
            // =====================================================

            System.out.println("\n========== AFTER DELETE ==========\n");

            readShipmentById(conn, insertedId);

        } catch (SQLException e) {

            e.printStackTrace();
        }
    }

    // =====================================================
    // INSERT
    // =====================================================

    public static int insertShipment(
            Connection conn,
            String trackingNumber,
            String description,
            double weightKg,
            String dimensions,
            String status,
            String originAddress,
            String destAddress,
            LocalDate createdDate,
            LocalDate estimatedDate,
            int shipperId,
            int receiverId,
            int driverId,
            int routeId,
            int vehicleId
    ) throws SQLException {

        String sql =
                "INSERT INTO Shipment (" +
                        "tracking_number, description, " +
                        "weight_kg, dimensions, status, " +
                        "origin_address, dest_address, " +
                        "created_date, estimated_delivery_date, " +
                        "shipper_id, receiver_id, driver_id, " +
                        "route_id, vehicle_id" +
                        ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                        "RETURNING shipment_id";

        try (PreparedStatement pstmt =
                     conn.prepareStatement(sql)) {

            pstmt.setString(1, trackingNumber);

            pstmt.setString(2, description);

            pstmt.setDouble(3, weightKg);

            pstmt.setString(4, dimensions);

            pstmt.setString(5, status);

            pstmt.setString(6, originAddress);

            pstmt.setString(7, destAddress);

            pstmt.setDate(8, Date.valueOf(createdDate));

            pstmt.setDate(9, Date.valueOf(estimatedDate));

            pstmt.setInt(10, shipperId);

            pstmt.setInt(11, receiverId);

            pstmt.setInt(12, driverId);

            pstmt.setInt(13, routeId);

            pstmt.setInt(14, vehicleId);

            ResultSet rs =
                    pstmt.executeQuery();

            if (rs.next()) {

                int generatedId =
                        rs.getInt("shipment_id");

                System.out.println(
                        "Shipment inserted successfully!"
                );

                System.out.println(
                        "Generated shipment_id: "
                                + generatedId
                );

                return generatedId;
            }
        }

        return -1;
    }

    // =====================================================
    // READ ALL
    // =====================================================

    public static void readAllShipments(
            Connection conn
    ) throws SQLException {

        String sql =
                "SELECT * FROM Shipment " +
                        "ORDER BY shipment_id";

        try (
                Statement stmt =
                        conn.createStatement();

                ResultSet rs =
                        stmt.executeQuery(sql)
        ) {

            int count = 0;

            while (rs.next()) {

                printShipment(rs);

                count++;
            }

            System.out.println(
                    "\nTotal shipments: " + count
            );
        }
    }

    // =====================================================
    // READ BY ID
    // =====================================================

    public static void readShipmentById(
            Connection conn,
            int shipmentId
    ) throws SQLException {

        String sql =
                "SELECT * FROM Shipment " +
                        "WHERE shipment_id = ?";

        try (
                PreparedStatement pstmt =
                        conn.prepareStatement(sql)
        ) {

            pstmt.setInt(1, shipmentId);

            ResultSet rs =
                    pstmt.executeQuery();

            if (rs.next()) {

                printShipment(rs);

            } else {

                System.out.println(
                        "Shipment not found."
                );
            }
        }
    }

    // =====================================================
    // UPDATE
    // =====================================================

    public static void updateShipment(
            Connection conn,
            int shipmentId,
            String newStatus,
            String newDescription
    ) throws SQLException {

        String sql =
                "UPDATE Shipment " +
                        "SET status = ?, description = ? " +
                        "WHERE shipment_id = ?";

        try (
                PreparedStatement pstmt =
                        conn.prepareStatement(sql)
        ) {

            pstmt.setString(1, newStatus);

            pstmt.setString(2, newDescription);

            pstmt.setInt(3, shipmentId);

            int rowsUpdated =
                    pstmt.executeUpdate();

            if (rowsUpdated > 0) {

                System.out.println(
                        "Shipment updated successfully."
                );

            } else {

                System.out.println(
                        "Shipment not found."
                );
            }
        }
    }

    // =====================================================
    // DELETE
    // =====================================================

    public static void deleteShipment(
            Connection conn,
            int shipmentId
    ) throws SQLException {

        String sql =
                "DELETE FROM Shipment " +
                        "WHERE shipment_id = ?";

        try (
                PreparedStatement pstmt =
                        conn.prepareStatement(sql)
        ) {

            pstmt.setInt(1, shipmentId);

            int rowsDeleted =
                    pstmt.executeUpdate();

            if (rowsDeleted > 0) {

                System.out.println(
                        "Shipment deleted successfully."
                );

            } else {

                System.out.println(
                        "Shipment not found."
                );
            }
        }
    }

    // =====================================================
    // PRINT HELPER
    // =====================================================

    private static void printShipment(
            ResultSet rs
    ) throws SQLException {

        System.out.printf(
                "ID: %-3d | Tracking: %-18s | Status: %-12s | Weight: %-8.2f | From: %-22s | To: %-22s\n",

                rs.getInt("shipment_id"),

                rs.getString("tracking_number"),

                rs.getString("status"),

                rs.getDouble("weight_kg"),

                rs.getString("origin_address"),

                rs.getString("dest_address")
        );
    }
}