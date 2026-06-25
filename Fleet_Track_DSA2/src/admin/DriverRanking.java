package admin;

import java.sql.*;
import java.util.Scanner;

import util.DBUtil;

public class DriverRanking {

    public static void menu(Scanner sc) {

        int choice;

        while (true) {

            System.out.println("\n-----------------------------");
            System.out.println("       DRIVER RANKING        ");
            System.out.println("-----------------------------");
            System.out.println("  1. Add Driver Score");
            System.out.println("  2. Show Rankings");
            System.out.println("  3. Back");
            System.out.println("-----------------------------");
            System.out.print("Enter choice: ");

            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1: addDriver(sc);   break;
                case 2: showRankings();  break;
                case 3: return;
                default: System.out.println("Invalid choice. Please enter 1-3.");
            }
        }
    }

    private static void addDriver(Scanner sc) {

        System.out.print("Enter Driver ID   : ");
        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Driver Name : ");
        String name = sc.nextLine().trim();

        System.out.print("Enter Score       : ");
        int score = sc.nextInt();
        sc.nextLine();

        Connection conn = DBUtil.getConnection();
        if (conn == null) return;

        String sql = "INSERT INTO drivers (id, name, score) VALUES (?, ?, ?) " +
                     "ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, score = EXCLUDED.score";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setInt(3, score);
            ps.executeUpdate();

            System.out.println("Driver saved: ID=" + id + "  Name=" + name + "  Score=" + score);
            System.out.println("(Stored in PostgreSQL → drivers)");

        } catch (SQLException e) {
            System.out.println("[DB] Error saving driver: " + e.getMessage());
        }
    }

    private static void showRankings() {

        Connection conn = DBUtil.getConnection();
        if (conn == null) return;

        try (Statement stmt = conn.createStatement();
             ResultSet rs   = stmt.executeQuery(
                     "SELECT id, name, score FROM drivers ORDER BY score DESC")) {

            if (!rs.isBeforeFirst()) {
                System.out.println("No drivers found. Add drivers first.");
                return;
            }

            System.out.println("\n--- Driver Rankings (from PostgreSQL) ---");
            System.out.println("Rank | ID  | Name             | Score");
            System.out.println("-----|-----|------------------|------");

            int rank = 1;
            while (rs.next()) {
                System.out.printf("%-5d| %-4d| %-17s| %d%n",
                        rank++,
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("score"));
            }

        } catch (SQLException e) {
            System.out.println("[DB] Error reading driver rankings: " + e.getMessage());
        }
    }
}
