package com.sms.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Utility class responsible for managing JDBC connections to MySQL.
 * Reads connection settings from src/main/resources/db.properties so you can
 * update credentials in one place without editing Java code.
 */
public class DBConnection {

    private static final String PROPERTIES_FILE = "db.properties";

    private static String driver = "com.mysql.cj.jdbc.Driver";
    private static String url = "jdbc:mysql://localhost:3306/studentdb?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8";
    private static String username = "root";
    private static String password = "root";

    // Static initializer block runs once when the class is first loaded.
    static {
        loadProperties();
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(
                "MySQL JDBC Driver not found (" + driver + "). Ensure mysql-connector-j is on the classpath.", e
            );
        }
    }

    private DBConnection() {
        // Private constructor prevents creating objects of this utility class.
    }

    private static void loadProperties() {
        Properties props = new Properties();
        try (InputStream input = DBConnection.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (input != null) {
                props.load(input);
                driver = props.getProperty("db.driver", driver).trim();
                url = props.getProperty("db.url", url).trim();
                username = props.getProperty("db.username", username).trim();
                password = props.getProperty("db.password", password);
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not read " + PROPERTIES_FILE + ", using default settings: " + e.getMessage());
        }
    }

    /**
     * Opens and returns a new JDBC Connection to the MySQL database.
     * Callers should always close the connection using try-with-resources.
     *
     * @return active MySQL Connection
     * @throws SQLException if a database access error occurs
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }
}
