package com.library.common.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import com.library.common.config.Config;

public class DBConnection {
    private static volatile Connection connection = null;

    private DBConnection() {
    }

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                synchronized (DBConnection.class) {
                    if (connection == null || connection.isClosed()) {
                        Class.forName("com.mysql.cj.jdbc.Driver");

                        String url = Config.get("db.url", "jdbc:mysql://localhost:3306/mydb");
                        String user = Config.get("db.user", "root");
                        String password = Config.get("db.password", "password");

                        connection = DriverManager.getConnection(url, user, password);
                    }
                }
            }
            return connection;
        } catch (SQLException e) {
            throw new RuntimeException("Error connecting to the database: " + e.getMessage(), e);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("JDBC Driver not found: " + e.getMessage(), e);
        }
    }
}