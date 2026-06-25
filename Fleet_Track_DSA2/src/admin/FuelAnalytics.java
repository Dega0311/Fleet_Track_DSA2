package admin;

import java.sql.*;
import java.util.Scanner;

import dsa.FenwickTree;
import util.DBUtil;

public class FuelAnalytics {

    private FenwickTree fenwick = new FenwickTree();

    /** Seed the FenwickTree from PostgreSQL on startup. */
    public FuelAnalytics() {
        Connection conn = DBUtil.getConnection();
        if (conn == null) return;

        try (Statement stmt = conn.createStatement();
             ResultSet rs   = stmt.executeQuery(
                     "SELECT day, fuel_litres FROM fuel_records ORDER BY day")) {

            while (rs.next()) {
                int day  = rs.getInt("day");
                int fuel = rs.getInt("fuel_litres");
                fenwick.update(day, fuel);
            }

        } catch (SQLException e) {
            System.out.println("[DB] Error loading fuel records: " + e.getMessage());
        }
    }

    public void menu(Scanner sc) {

        int choice;

        while (true) {

            System.out.println("\n-----------------------------");
            System.out.println("       FUEL ANALYTICS        ");
            System.out.println("-----------------------------");
            System.out.println("  1. Add Fuel Record");
            System.out.println("  2. Query Total Fuel (Day 1 to N)");
            System.out.println("  3. Show All Records");
            System.out.println("  4. Back");
            System.out.println("-----------------------------");
            System.out.print("Enter choice: ");

            choice = sc.nextInt();

            switch (choice) {

                case 1:
                    System.out.print("Enter day number (1-99): ");
                    int day  = sc.nextInt();
                    System.out.print("Enter fuel used (litres): ");
                    int fuel = sc.nextInt();

                    saveFuelRecord(day, fuel);
                    fenwick.update(day, fuel);

                    System.out.println("Fuel record saved for Day " + day
                            + ": " + fuel + " litres.");
                    System.out.println("(Stored in PostgreSQL → fuel_records)");
                    break;

                case 2:
                    System.out.print("Enter day number to query total up to: ");
                    int qDay  = sc.nextInt();
                    int total = fenwick.query(qDay);
                    System.out.println("Total fuel used from Day 1 to Day "
                            + qDay + ": " + total + " litres.");
                    break;

                case 3:
                    showAllRecords();
                    break;

                case 4:
                    return;

                default:
                    System.out.println("Invalid choice. Please enter 1-4.");
            }
        }
    }

    private void saveFuelRecord(int day, int fuel) {
        Connection conn = DBUtil.getConnection();
        if (conn == null) return;

        String sql = "INSERT INTO fuel_records (day, fuel_litres) VALUES (?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, day);
            ps.setInt(2, fuel);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("[DB] Error saving fuel record: " + e.getMessage());
        }
    }

    private void showAllRecords() {
        Connection conn = DBUtil.getConnection();
        if (conn == null) return;

        try (Statement stmt = conn.createStatement();
             ResultSet rs   = stmt.executeQuery(
                     "SELECT day, fuel_litres FROM fuel_records ORDER BY day")) {

            if (!rs.isBeforeFirst()) {
                System.out.println("No fuel records found.");
                return;
            }

            System.out.println("\n--- Fuel Records (from PostgreSQL) ---");
            System.out.println("Day  | Fuel (L)");
            System.out.println("-----|----------");
            while (rs.next()) {
                System.out.printf("%-5d| %d%n",
                        rs.getInt("day"), rs.getInt("fuel_litres"));
            }

        } catch (SQLException e) {
            System.out.println("[DB] Error reading fuel records: " + e.getMessage());
        }
    }
}
