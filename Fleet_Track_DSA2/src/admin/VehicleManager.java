package admin;

import java.sql.*;
import java.util.Scanner;

import dsa.AVLTree;
import model.Vehicle;
import util.DBUtil;

public class VehicleManager {

    private AVLTree tree = new AVLTree();

    /** Load existing vehicles from PostgreSQL into the AVL Tree on startup. */
    public VehicleManager() {
        Connection conn = DBUtil.getConnection();
        if (conn == null) return;

        try (Statement stmt = conn.createStatement();
             ResultSet rs   = stmt.executeQuery("SELECT id, name FROM vehicles ORDER BY id")) {

            while (rs.next()) {
                int    id   = rs.getInt("id");
                String name = rs.getString("name");
                tree.root = tree.insert(tree.root, new Vehicle(id, name));
            }

        } catch (SQLException e) {
            System.out.println("[DB] Error loading vehicles: " + e.getMessage());
        }
    }

    public void menu(Scanner sc) {

        int choice;

        while (true) {

            System.out.println("\n-----------------------------");
            System.out.println("     VEHICLE MANAGEMENT      ");
            System.out.println("-----------------------------");
            System.out.println("  1. Add Vehicle");
            System.out.println("  2. Display All Vehicles");
            System.out.println("  3. Back");
            System.out.println("-----------------------------");
            System.out.print("Enter choice: ");

            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1: addVehicle(sc);    break;
                case 2: displayVehicles(); break;
                case 3: return;
                default: System.out.println("Invalid choice. Please enter 1-3.");
            }
        }
    }

    private void addVehicle(Scanner sc) {

        System.out.print("Enter Vehicle ID   : ");
        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Vehicle Name : ");
        String name = sc.nextLine().trim();

        Connection conn = DBUtil.getConnection();
        if (conn == null) return;

        String sql = "INSERT INTO vehicles (id, name) VALUES (?, ?) " +
                     "ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, name);
            ps.executeUpdate();

            Vehicle v = new Vehicle(id, name);
            tree.root = tree.insert(tree.root, v);

            System.out.println("Vehicle saved: " + v);
            System.out.println("(Stored in PostgreSQL → vehicles)");

        } catch (SQLException e) {
            System.out.println("[DB] Error saving vehicle: " + e.getMessage());
        }
    }

    private void displayVehicles() {

        Connection conn = DBUtil.getConnection();
        if (conn == null) return;

        try (Statement stmt = conn.createStatement();
             ResultSet rs   = stmt.executeQuery(
                     "SELECT id, name FROM vehicles ORDER BY id")) {

            boolean found = false;
            System.out.println("\n--- All Vehicles (sorted by ID in AVL Tree) ---");
            tree.display(tree.root);

            // Also show live count from DB
            try (Statement s2 = conn.createStatement();
                 ResultSet r2 = s2.executeQuery("SELECT COUNT(*) FROM vehicles")) {
                if (r2.next()) {
                    System.out.println("Total: " + r2.getInt(1) + " vehicle(s) in PostgreSQL.");
                }
            }

        } catch (SQLException e) {
            System.out.println("[DB] Error reading vehicles: " + e.getMessage());
        }
    }
}
