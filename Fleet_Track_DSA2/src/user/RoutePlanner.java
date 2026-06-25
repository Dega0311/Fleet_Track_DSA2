package user;

import java.sql.*;
import java.util.Scanner;

import dsa.Dijkstra;
import util.DBUtil;

public class RoutePlanner {

    public void shortestRoute(Scanner sc) {

        System.out.println("\n--- Shortest Route Planner (Nodes 0 to 4) ---");
        System.out.print("Enter source node      (0-4): ");
        int src  = sc.nextInt();

        System.out.print("Enter destination node (0-4): ");
        int dest = sc.nextInt();

        Dijkstra d        = new Dijkstra();
        int      distance = d.shortestRoute(src, dest);

        if (distance >= 0) {
            saveRoute(src, dest, distance);
            System.out.println("(Route saved in PostgreSQL → routes)");
        }

        // Show all saved routes
        showRouteHistory();
    }

    private void saveRoute(int src, int dest, int distance) {
        Connection conn = DBUtil.getConnection();
        if (conn == null) return;

        String sql = "INSERT INTO routes (source_node, destination_node, shortest_distance) VALUES (?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, src);
            ps.setInt(2, dest);
            ps.setInt(3, distance);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("[DB] Error saving route: " + e.getMessage());
        }
    }

    private void showRouteHistory() {
        Connection conn = DBUtil.getConnection();
        if (conn == null) return;

        try (Statement stmt = conn.createStatement();
             ResultSet rs   = stmt.executeQuery(
                     "SELECT source_node, destination_node, shortest_distance FROM routes ORDER BY id")) {

            if (!rs.isBeforeFirst()) return;

            System.out.println("\n--- Route History (from PostgreSQL) ---");
            System.out.println("Source | Dest | Distance");
            System.out.println("-------|------|----------");
            while (rs.next()) {
                System.out.printf("%-7d| %-5d| %d%n",
                        rs.getInt("source_node"),
                        rs.getInt("destination_node"),
                        rs.getInt("shortest_distance"));
            }

        } catch (SQLException e) {
            System.out.println("[DB] Error reading routes: " + e.getMessage());
        }
    }
}
