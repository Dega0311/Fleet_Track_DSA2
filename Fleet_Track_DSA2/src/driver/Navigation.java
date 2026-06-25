package driver;

import java.sql.*;
import java.util.Scanner;

import dsa.Dijkstra;
import util.DBUtil;

public class Navigation {

    public void navigate(Scanner sc) {

        System.out.println("\n--- Navigation (Nodes 0 to 4) ---");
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
}
