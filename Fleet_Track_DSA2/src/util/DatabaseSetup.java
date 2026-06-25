package util;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Run this class ONCE to create all tables in your PostgreSQL database.
 * It is safe to run multiple times (uses IF NOT EXISTS).
 *
 * Usage: right-click DatabaseSetup.java → Run As → Java Application
 */
public class DatabaseSetup {

    public static void createTables() {
        Connection conn = DBUtil.getConnection();
        if (conn == null) {
            System.out.println("[Setup] Cannot create tables – no DB connection.");
            return;
        }

        String[] ddl = {

            // ── vehicles ──────────────────────────────────────────────────
            "CREATE TABLE IF NOT EXISTS vehicles (" +
            "  id   INT PRIMARY KEY," +
            "  name VARCHAR(100) NOT NULL" +
            ")",

            // ── drivers ───────────────────────────────────────────────────
            "CREATE TABLE IF NOT EXISTS drivers (" +
            "  id    INT PRIMARY KEY," +
            "  name  VARCHAR(100) NOT NULL," +
            "  score INT NOT NULL DEFAULT 0" +
            ")",

            // ── trips ─────────────────────────────────────────────────────
            "CREATE TABLE IF NOT EXISTS trips (" +
            "  trip_id     INT PRIMARY KEY," +
            "  source      VARCHAR(100) NOT NULL," +
            "  destination VARCHAR(100) NOT NULL," +
            "  status      VARCHAR(50)  NOT NULL DEFAULT 'Pending'" +
            ")",

            // ── fuel_records ──────────────────────────────────────────────
            "CREATE TABLE IF NOT EXISTS fuel_records (" +
            "  id           SERIAL PRIMARY KEY," +
            "  day          INT NOT NULL," +
            "  fuel_litres  INT NOT NULL" +
            ")",

            // ── routes ────────────────────────────────────────────────────
            "CREATE TABLE IF NOT EXISTS routes (" +
            "  id                SERIAL PRIMARY KEY," +
            "  source_node       INT NOT NULL," +
            "  destination_node  INT NOT NULL," +
            "  shortest_distance INT NOT NULL" +
            ")",

            // ── cargo_runs + cargo_items (normalised) ─────────────────────
            "CREATE TABLE IF NOT EXISTS cargo_runs (" +
            "  id           SERIAL PRIMARY KEY," +
            "  capacity     INT NOT NULL," +
            "  max_value    INT NOT NULL," +
            "  created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
            ")",

            "CREATE TABLE IF NOT EXISTS cargo_items (" +
            "  id          SERIAL PRIMARY KEY," +
            "  run_id      INT NOT NULL REFERENCES cargo_runs(id) ON DELETE CASCADE," +
            "  item_no     INT NOT NULL," +
            "  weight      INT NOT NULL," +
            "  value       INT NOT NULL" +
            ")"
        };

        try (Statement stmt = conn.createStatement()) {
            for (String sql : ddl) {
                stmt.execute(sql);
            }
            System.out.println("[Setup] All tables created (or already exist).");
        } catch (SQLException e) {
            System.out.println("[Setup] ERROR creating tables: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /** Standalone entry point – run once to initialise the schema. */
    public static void main(String[] args) {
        createTables();
        DBUtil.close();
    }
}
