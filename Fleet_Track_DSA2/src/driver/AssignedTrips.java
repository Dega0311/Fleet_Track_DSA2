package driver;

import java.sql.*;
import java.util.Scanner;

import util.DBUtil;

public class AssignedTrips {

    public void menu(Scanner sc) {

        int choice;

        while (true) {

            System.out.println("\n-----------------------------");
            System.out.println("       ASSIGNED TRIPS        ");
            System.out.println("-----------------------------");
            System.out.println("  1. Add Trip");
            System.out.println("  2. View All Trips");
            System.out.println("  3. Back");
            System.out.println("-----------------------------");
            System.out.print("Enter choice: ");

            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1: addTrip(sc);   break;
                case 2: showTrips();   break;
                case 3: return;
                default: System.out.println("Invalid choice. Please enter 1-3.");
            }
        }
    }

    private void addTrip(Scanner sc) {

        System.out.print("Enter Trip ID          : ");
        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Source           : ");
        String src  = sc.nextLine().trim();

        System.out.print("Enter Destination      : ");
        String dest = sc.nextLine().trim();

        System.out.print("Enter Status (Pending/In Progress/Completed): ");
        String status = sc.nextLine().trim();

        Connection conn = DBUtil.getConnection();
        if (conn == null) return;

        String sql = "INSERT INTO trips (trip_id, source, destination, status) VALUES (?, ?, ?, ?) " +
                     "ON CONFLICT (trip_id) DO UPDATE " +
                     "SET source = EXCLUDED.source, destination = EXCLUDED.destination, status = EXCLUDED.status";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, src);
            ps.setString(3, dest);
            ps.setString(4, status);
            ps.executeUpdate();

            System.out.println("Trip saved: " + id + " | " + src + " -> " + dest + " | " + status);
            System.out.println("(Stored in PostgreSQL → trips)");

        } catch (SQLException e) {
            System.out.println("[DB] Error saving trip: " + e.getMessage());
        }
    }

    private void showTrips() {

        Connection conn = DBUtil.getConnection();
        if (conn == null) return;

        try (Statement stmt = conn.createStatement();
             ResultSet rs   = stmt.executeQuery(
                     "SELECT trip_id, source, destination, status FROM trips ORDER BY trip_id")) {

            if (!rs.isBeforeFirst()) {
                System.out.println("No trips found. Add a trip first.");
                return;
            }

            System.out.println("\n--- All Trips (from PostgreSQL) ---");
            System.out.println("ID   | Source          | Destination     | Status");
            System.out.println("-----|-----------------|-----------------|----------");
            while (rs.next()) {
                System.out.printf("%-5d| %-16s| %-16s| %s%n",
                        rs.getInt("trip_id"),
                        rs.getString("source"),
                        rs.getString("destination"),
                        rs.getString("status"));
            }

        } catch (SQLException e) {
            System.out.println("[DB] Error reading trips: " + e.getMessage());
        }
    }
}
