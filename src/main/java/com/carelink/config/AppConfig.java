package com.carelink.config;

import java.io.File;
import java.nio.file.Paths;

/**
 * AppConfig — centralised application configuration.
 *
 * Database: H2 embedded (file mode).
 * The database file is stored at:
 *   [user home]/CareLink/carelink
 * e.g.  C:\Users\DELL\CareLink\carelink.mv.db
 *
 * No external MySQL / database server is required.
 * H2 auto-creates the file on first launch.
 */
public class AppConfig {

    // ── Database path ──────────────────────────────────────────────────────────
    /** Absolute path to the CareLink data directory (created automatically). */
    public static String getDataDirectory() {
        String home = System.getProperty("user.home");
        File dir = Paths.get(home, "CareLink").toFile();
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir.getAbsolutePath();
    }

    /**
     * H2 file-mode JDBC URL.
     * DB_MODE=mem  →  in-memory (for tests)
     * anything else → persistent file in ~/CareLink/
     */
    public static String getJdbcUrl() {
        // Allow test overrides via system property
        String mode = System.getProperty("DB_MODE", "file");
        if ("mem".equalsIgnoreCase(mode)) {
            return "jdbc:h2:mem:carelink;DB_CLOSE_DELAY=-1;MODE=MySQL;DATABASE_TO_LOWER=TRUE";
        }
        String dbPath = Paths.get(getDataDirectory(), "carelink").toString();
        return "jdbc:h2:file:" + dbPath
                + ";MODE=MySQL"
                + ";DATABASE_TO_LOWER=TRUE"
                + ";AUTO_SERVER=TRUE";
    }

    // H2 embedded — no username / password required, but H2 accepts these defaults
    public static String getDbUsername() { return "sa"; }
    public static String getDbPassword() { return ""; }

    // Legacy helpers kept for compatibility with error messages
    public static String getDbHost()     { return "embedded"; }
    public static String getDbPort()     { return "0"; }
    public static String getDbName()     { return "carelink"; }
}
