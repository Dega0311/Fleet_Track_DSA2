# Connecting FleetTrack to PostgreSQL (pgAdmin4)

## Step 1 — Download the PostgreSQL JDBC Driver

1. Go to https://jdbc.postgresql.org/download/
2. Download the latest **postgresql-XX.X.X.jar**
3. In Eclipse:
   - Right-click your project → **Build Path → Configure Build Path**
   - Go to the **Libraries** tab → **Add External JARs...**
   - Select the downloaded `.jar` file → **Apply and Close**

---

## Step 2 — Create the Database in pgAdmin4

1. Open **pgAdmin4**
2. In the left panel, expand **Servers → PostgreSQL**
3. Right-click **Databases → Create → Database**
4. Name it: `fleettrack` → Save

Then run the schema:
1. Right-click `fleettrack` → **Query Tool**
2. Open `fleettrack_schema.sql` (in this project root folder)
3. Click the **Run** button (▶) — all tables will be created

---

## Step 3 — Edit DBUtil.java

Open `src/util/DBUtil.java` and update these three lines:

```java
private static final String DB_URL  = "jdbc:postgresql://localhost:5432/fleettrack";
private static final String DB_USER = "postgres";          // your pgAdmin username
private static final String DB_PASS = "your_password_here"; // your pgAdmin password
```

- `DB_URL`: change `localhost:5432` if your PostgreSQL runs on a different port
- `DB_USER`: default is `postgres`
- `DB_PASS`: the password you set when installing PostgreSQL

---

## Step 4 — Run the Application

Run `FleetTrackMain.java` as a Java Application.

On startup you will see:
```
[DB] Connected to PostgreSQL successfully.
[Setup] All tables created (or already exist).
```

All data is now stored in PostgreSQL instead of CSV files.

---

## Verifying Data in pgAdmin4

After using the app, check your data:
1. In pgAdmin4, expand `fleettrack → Schemas → public → Tables`
2. Right-click any table → **View/Edit Data → All Rows**

---

## Troubleshooting

| Error | Fix |
|---|---|
| `PostgreSQL JDBC driver not found` | Re-check Step 1 — JAR not on build path |
| `Could not connect to the database` | Wrong password or PostgreSQL service not running |
| `relation "vehicles" does not exist` | Run `fleettrack_schema.sql` in pgAdmin4 first |
| Port error | Check pgAdmin4 → your server's **Properties → Connection** for the correct port |
