package com.example.finalproject_patterns;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Database {

    private static final Logger LOGGER =
            Logger.getLogger(Database.class.getName());

    public static Connection getConnection() throws SQLException {

        String url = System.getProperty(
                "db.url",
                "jdbc:sqlite:conference.db"
        );

        try {
            Connection connection = DriverManager.getConnection(url);

            try (Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA foreign_keys = ON");
            }

            return connection;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Could not connect to database", e);
            throw e;
        }
    }
}
