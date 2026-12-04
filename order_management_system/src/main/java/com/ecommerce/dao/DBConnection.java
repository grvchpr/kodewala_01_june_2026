
package com.ecommerce.dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DBConnection {

    private static final String CONFIG_FILE = "db.properties";

    private DBConnection() {
        // Utility class: prevent object creation.
    }

    public static Connection getConnection() throws SQLException {
        Properties properties = new Properties();

        try (InputStream input = DBConnection.class
                .getClassLoader()
                .getResourceAsStream(CONFIG_FILE)) {

            if (input == null) {
                throw new SQLException(
                    "Cannot find db.properties on the classpath. "
                    + "Check src/main/resources."
                );
            }

            properties.load(input);

        } catch (IOException e) {
            throw new SQLException(
                "Unable to read db.properties.", e
            );
        }

        String url = properties.getProperty("db.url");
        String username = properties.getProperty("db.username");
        String password = properties.getProperty("db.password");
        String driver = properties.getProperty("db.driver");

        if (url == null || username == null
                || password == null || driver == null) {
            throw new SQLException(
                "Missing database configuration in db.properties."
            );
        }

        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                "MySQL JDBC driver not found. Add Connector/J "
                + "to the Eclipse Build Path.", e
            );
        }

        return DriverManager.getConnection(
            url.trim(),
            username.trim(),
            password
        );
    }
}
