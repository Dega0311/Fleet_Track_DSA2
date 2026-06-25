package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Manages the single JDBC connection to PostgreSQL.
 *
 * Edit the three constants below to match your pgAdmin4 setup:
 *   DB_URL  – jdbc:postgresql://host:port/database_name
 *   DB_USER – your PostgreSQL username  (default: postgres)
 *   DB_PASS – your PostgreSQL password
 */
public class DBUtil {

    // ── !! CHANGE THESE TO MATCH YOUR PGADMIN4 SETUP !! ──────────────────
    private static final String DB_URL  = "jdbc:postgresql://localhost:5432/fleetrack";
    private static final String DB_USER = "postgres";
    private static final String DB_PASS = "Bhanu";
    // ─────────────────────────────────────────────────────────────────────

    private static Connection connection = null;

    /**
     * Returns a shared (singleton) connection.
     * Call DBUtil.getConnection() anywhere you need to talk to the database.
     */
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                // Load the PostgreSQL JDBC driver
                Class.forName("org.postgresql.Driver");
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                System.out.println("[DB] Connected to PostgreSQL successfully.");
            }
        } catch (ClassNotFoundException e) {
            System.out.println("[DB] ERROR: PostgreSQL JDBC driver not found.");
            System.out.println("     Download postgresql-xx.x.x.jar and add it to your build path.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("[DB] ERROR: Could not connect to the database.");
            System.out.println("     Check DB_URL, DB_USER, DB_PASS in DBUtil.java");
            e.printStackTrace();
        }
        return connection;
    }

    /** Closes the shared connection (call on app exit). */
    public static void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] Connection closed.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
