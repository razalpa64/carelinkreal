package com.carelink.util;
 
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;
 
public class SessionManager {
    private static final String SESSION_FILE = "session.properties";
    private static final String PROP_USERNAME = "remembered_username";
 
    public static void saveSession(String username) {
        try {
            Properties props = new Properties();
            props.setProperty(PROP_USERNAME, username);
            try (FileOutputStream out = new FileOutputStream(SESSION_FILE)) {
                props.store(out, "CareLink User Session");
            }
        } catch (Exception e) {
            System.err.println("Failed to save session: " + e.getMessage());
        }
    }
 
    public static String getRememberedUser() {
        File file = new File(SESSION_FILE);
        if (!file.exists()) {
            return null;
        }
        try {
            Properties props = new Properties();
            try (FileInputStream in = new FileInputStream(file)) {
                props.load(in);
            }
            return props.getProperty(PROP_USERNAME);
        } catch (Exception e) {
            System.err.println("Failed to read session: " + e.getMessage());
            return null;
        }
    }
 
    public static void clearSession() {
        try {
            File file = new File(SESSION_FILE);
            if (file.exists()) {
                file.delete();
            }
        } catch (Exception e) {
            System.err.println("Failed to clear session: " + e.getMessage());
        }
    }
}
