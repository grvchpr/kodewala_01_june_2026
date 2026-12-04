package com.kodewala.ecommerce.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DBConnection {
    private DBConnection() {}

    public static Connection getConnection() throws SQLException, IOException {
        Properties properties = new Properties();
        try (InputStream input = DBConnection.class.getResourceAsStream("/db.properties")) {
            if (input == null) {
                throw new IOException("Missing db.properties. Copy db.properties.example and configure it.");
            }
            properties.load(input);
        }
        String url = required(properties, "db.url");
        String username = required(properties, "db.username");
        String password = required(properties, "db.password");
        return DriverManager.getConnection(url, username, password);
    }

    private static String required(Properties properties, String key) throws IOException {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank() || value.startsWith("YOUR_MYSQL_")) {
            throw new IOException("Missing or placeholder property: " + key);
        }
        return value.trim();
    }
}
