package user;

import java.sql.*;
import java.util.Scanner;

import dsa.Knapsack;
import util.DBUtil;

public class CargoManager {

    public void optimizeCargo(Scanner sc) {

        int choice;

        while (true) {

            System.out.println("\n-----------------------------");
            System.out.println("     CARGO OPTIMIZATION      ");
            System.out.println("-----------------------------");
            System.out.println("  1. Run Optimization");
            System.out.println("  2. View Past Results");
            System.out.println("  3. Back");
            System.out.println("-----------------------------");
            System.out.print("Enter choice: ");

            choice = sc.nextInt();

            switch (choice) {
                case 1: runOptimization(sc); break;
                case 2: viewResults();       break;
                case 3: return;
                default: System.out.println("Invalid choice. Please enter 1-3.");
            }
        }
    }

    private void runOptimization(Scanner sc) {

        System.out.print("Enter number of cargo items: ");
        int n = sc.nextInt();

        int[] weights = new int[n];
        int[] values  = new int[n];

        for (int i = 0; i < n; i++) {
            System.out.print("  Item " + (i + 1) + " weight: ");
            weights[i] = sc.nextInt();
            System.out.print("  Item " + (i + 1) + " value : ");
            values[i]  = sc.nextInt();
        }

        System.out.print("Enter max weight capacity: ");
        int W = sc.nextInt();

        Knapsack ks     = new Knapsack();
        int      result = ks.solve(W, weights, values, n);

        System.out.println("\nMax cargo value that fits: " + result);

        saveCargoRun(n, weights, values, W, result);
        System.out.println("(Results saved in PostgreSQL → cargo_runs / cargo_items)");
    }

    private void saveCargoRun(int n, int[] weights, int[] values, int capacity, int maxValue) {
        Connection conn = DBUtil.getConnection();
        if (conn == null) return;

        try {
            // Insert the run, get generated run_id
            String runSql = "INSERT INTO cargo_runs (capacity, max_value) VALUES (?, ?) RETURNING id";
            int runId;

            try (PreparedStatement ps = conn.prepareStatement(runSql)) {
                ps.setInt(1, capacity);
                ps.setInt(2, maxValue);
                ResultSet rs = ps.executeQuery();
                rs.next();
                runId = rs.getInt(1);
            }

            // Insert individual items
            String itemSql = "INSERT INTO cargo_items (run_id, item_no, weight, value) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(itemSql)) {
                for (int i = 0; i < n; i++) {
                    ps.setInt(1, runId);
                    ps.setInt(2, i + 1);
                    ps.setInt(3, weights[i]);
                    ps.setInt(4, values[i]);
                    ps.addBatch();
                }
                ps.executeBatch();
            }

        } catch (SQLException e) {
            System.out.println("[DB] Error saving cargo run: " + e.getMessage());
        }
    }

    private void viewResults() {

        Connection conn = DBUtil.getConnection();
        if (conn == null) return;

        String sql =
            "SELECT r.id AS run_id, r.capacity, r.max_value, r.created_at, " +
            "       i.item_no, i.weight, i.value " +
            "FROM cargo_runs r " +
            "JOIN cargo_items i ON i.run_id = r.id " +
            "ORDER BY r.id, i.item_no";

        try (Statement stmt = conn.createStatement();
             ResultSet rs   = stmt.executeQuery(sql)) {

            if (!rs.isBeforeFirst()) {
                System.out.println("No cargo records found.");
                return;
            }

            System.out.println("\n--- Cargo Records (from PostgreSQL) ---");
            System.out.println("RunID | Item | Weight | Value | Capacity | Max Value | Run Date");
            System.out.println("------|------|--------|-------|----------|-----------|----------");

            while (rs.next()) {
                System.out.printf("%-6d| %-5d| %-7d| %-6d| %-9d| %-10d| %s%n",
                        rs.getInt("run_id"),
                        rs.getInt("item_no"),
                        rs.getInt("weight"),
                        rs.getInt("value"),
                        rs.getInt("capacity"),
                        rs.getInt("max_value"),
                        rs.getTimestamp("created_at").toString());
            }

        } catch (SQLException e) {
            System.out.println("[DB] Error reading cargo records: " + e.getMessage());
        }
    }
}
