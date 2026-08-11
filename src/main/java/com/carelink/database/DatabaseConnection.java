package com.carelink.database;

import com.carelink.config.AppConfig;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * DatabaseConnection — H2 embedded file-mode database.
 *
 * ✅ No MySQL / external DB server needed.
 * ✅ Database file auto-created in ~/CareLink/carelink.mv.db on first run.
 * ✅ Schema initialised automatically from carelink_h2.sql on first run.
 */
public class DatabaseConnection {
    private static final Logger LOGGER = Logger.getLogger(DatabaseConnection.class.getName());

    static {
        try {
            Class.forName("org.h2.Driver");
        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.SEVERE, "H2 JDBC Driver not found in classpath!", e);
        }
    }

    /** Open and return a JDBC connection to the embedded H2 database. */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                AppConfig.getJdbcUrl(),
                AppConfig.getDbUsername(),
                AppConfig.getDbPassword());
    }

    /** Test whether the database is reachable. */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Database connection test failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Called once on application startup (from SplashController).
     * Runs the SQL schema script only if the 'users' table does not yet exist.
     * Subsequent runs skip the script — existing data is preserved.
     */
    public static void initializeDatabase() throws SQLException {
        // Check whether schema has already been set up
        boolean tablesExist = false;
        try (Connection conn = getConnection()) {
            DatabaseMetaData dbm = conn.getMetaData();
            try (ResultSet rs = dbm.getTables(null, null, "USERS", null)) {
                tablesExist = rs.next();
            }
        } catch (SQLException e) {
            tablesExist = false;
        }

        if (!tablesExist) {
            LOGGER.info("First launch detected — initialising database schema from carelink_h2.sql ...");
            executeSqlScriptFromClasspath("database/carelink_h2.sql");
            LOGGER.info("Database schema initialised successfully.");
        } else {
            LOGGER.info("Database schema already exists — skipping init.");
        }

        // ── Incremental migrations ─────────────────────────────────────────────
        runMigrationAddColumn("medical_records", "attachment_path", "VARCHAR(255) NULL");
        runMigrationCreateVitalsLogs();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /**
     * Silently adds a column to a table if it does not already exist.
     * Safe to run on every startup (idempotent).
     */
    private static void runMigrationAddColumn(String table, String column, String definition) {
        try (Connection conn = getConnection()) {
            DatabaseMetaData dbm = conn.getMetaData();
            try (ResultSet rs = dbm.getColumns(null, null, table.toUpperCase(), column.toUpperCase())) {
                if (!rs.next()) {
                    LOGGER.info("Migration: adding column '" + column + "' to '" + table + "' ...");
                    try (Statement stmt = conn.createStatement()) {
                        stmt.executeUpdate("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
                    }
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Migration (" + table + "." + column + ") skipped: " + e.getMessage());
        }
    }

    /** Ensure the vitals_logs table exists (added after initial schema). */
    private static void runMigrationCreateVitalsLogs() {
        try (Connection conn = getConnection()) {
            DatabaseMetaData dbm = conn.getMetaData();
            try (ResultSet rs = dbm.getTables(null, null, "VITALS_LOGS", null)) {
                if (!rs.next()) {
                    LOGGER.info("Migration: creating 'vitals_logs' table ...");
                    try (Statement stmt = conn.createStatement()) {
                        stmt.executeUpdate(
                            "CREATE TABLE vitals_logs (" +
                            "  id             INT AUTO_INCREMENT PRIMARY KEY," +
                            "  patient_id     INT NOT NULL," +
                            "  blood_pressure VARCHAR(20)," +
                            "  heart_rate     INT," +
                            "  blood_sugar    INT," +
                            "  weight         DOUBLE," +
                            "  temperature    DOUBLE," +
                            "  logged_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                            "  FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE" +
                            ")");
                    }
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Migration (vitals_logs) skipped: " + e.getMessage());
        }
    }

    /**
     * Reads and executes a SQL script bundled inside the JAR (classpath resource).
     * Statements are delimited by semicolons.
     * Lines beginning with '--' or '//' are treated as comments and ignored.
     */
    private static void executeSqlScriptFromClasspath(String resourcePath) throws SQLException {
        InputStream is = DatabaseConnection.class.getClassLoader().getResourceAsStream(resourcePath);
        if (is == null) {
            throw new SQLException("SQL script not found on classpath: " + resourcePath);
        }

        StringBuilder sqlBuilder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("--") || trimmed.startsWith("//")) continue;
                sqlBuilder.append(line).append("\n");
            }
        } catch (java.io.IOException e) {
            throw new SQLException("Failed to read SQL script: " + resourcePath, e);
        }

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            conn.setAutoCommit(false);
            try {
                for (String sql : sqlBuilder.toString().split(";")) {
                    String s = sql.trim();
                    if (!s.isEmpty()) {
                        stmt.execute(s);
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                LOGGER.log(Level.SEVERE, "Error executing script '" + resourcePath + "': " + e.getMessage(), e);
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /** User-friendly error message shown in the splash screen on failure. */
    public static String getFormattedErrorMessage(Exception e) {
        return "CareLink could not initialise its local database.\n\n" +
               "The database file is stored at:\n" +
               "  " + AppConfig.getDataDirectory() + "\\carelink.mv.db\n\n" +
               "Please make sure this directory is writable.\n\n" +
               "Technical details: " + e.getMessage();
    }
}
