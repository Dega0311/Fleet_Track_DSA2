-- ============================================================
--  FleetTrack PostgreSQL Schema
--  Run this in pgAdmin4 Query Tool to create the database
--  and all required tables.
-- ============================================================

-- 1. Create the database (run this line FIRST, connected as superuser)
--    If you already created it manually in pgAdmin, skip this line.
CREATE DATABASE fleetrack;

-- 2. Connect to the fleettrack database, then run the rest:
--    In pgAdmin4: right-click fleettrack → Query Tool

-- ── Vehicles ────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS vehicles (
    id   INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL
);

-- ── Drivers ─────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS drivers (
    id    INT PRIMARY KEY,
    name  VARCHAR(100) NOT NULL,
    score INT NOT NULL DEFAULT 0
);

-- ── Trips ───────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS trips (
    trip_id     INT PRIMARY KEY,
    source      VARCHAR(100) NOT NULL,
    destination VARCHAR(100) NOT NULL,
    status      VARCHAR(50)  NOT NULL DEFAULT 'Pending'
);

-- ── Fuel Records ────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS fuel_records (
    id           SERIAL PRIMARY KEY,
    day          INT NOT NULL,
    fuel_litres  INT NOT NULL
);

-- ── Routes ──────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS routes (
    id                SERIAL PRIMARY KEY,
    source_node       INT NOT NULL,
    destination_node  INT NOT NULL,
    shortest_distance INT NOT NULL
);

-- ── Cargo Runs (one row per knapsack execution) ──────────────
CREATE TABLE IF NOT EXISTS cargo_runs (
    id         SERIAL PRIMARY KEY,
    capacity   INT NOT NULL,
    max_value  INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ── Cargo Items (items belonging to a run) ───────────────────
CREATE TABLE IF NOT EXISTS cargo_items (
    id       SERIAL PRIMARY KEY,
    run_id   INT NOT NULL REFERENCES cargo_runs(id) ON DELETE CASCADE,
    item_no  INT NOT NULL,
    weight   INT NOT NULL,
    value    INT NOT NULL
);
