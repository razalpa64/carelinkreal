package com.carelink;
 
import com.carelink.database.DatabaseConnection;
 
public class DbInitializerRunner {
    public static void main(String[] args) {
        System.out.println("Running database initialization test...");
        System.out.println("DB Host: " + com.carelink.config.AppConfig.getDbHost());
        System.out.println("DB Name: " + com.carelink.config.AppConfig.getDbName());
        System.out.println("DB URL: " + com.carelink.config.AppConfig.getJdbcUrl());
        try {
            DatabaseConnection.initializeDatabase();
            System.out.println("Database initialization SUCCEEDED!");
        } catch (Exception e) {
            System.err.println("Database initialization FAILED!");
            e.printStackTrace();
        }
    }
}
