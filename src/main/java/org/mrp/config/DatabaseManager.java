package org.mrp.config;

import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DatabaseManager {
    private static final Logger LOGGER = Logger.getLogger(DatabaseManager.class.getName());

    public static Connection getConnection(){
        String host = getEnv("POSTGRES_HOST", "localhost");
        String port = getEnv("POSTGRES_PORT", "15432");
        String database = getEnv("POSTGRES_DB", "testdb");
        String jdbcURL = "jdbc:postgresql://" + host + ":" + port + "/" + database;
        String username = System.getenv("POSTGRES_USER");
        String password = System.getenv("POSTGRES_PASSWORD");

        try {
            Class.forName("org.postgresql.Driver");
            return DriverManager.getConnection(jdbcURL, username, password);
        }catch (Exception e) {
            LOGGER.log(Level.WARNING, e.getMessage());
            return null;
        }
    }

    private static String getEnv(String key, String fallback) {
        String value = System.getenv(key);
        if(value == null || value.isBlank()){
            return fallback;
        }
        return value;
    }
}
