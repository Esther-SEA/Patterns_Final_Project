package com.example.finalproject_patterns;
import com.example.finalproject_patterns.exception.DataAccessException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public final class DatabaseInitializer {

    private static final Logger LOGGER = Logger.getLogger(DatabaseInitializer.class.getName());

    private static final String SCHEMA_SCRIPT = "/sql/schema.sql";
    private static final String SEED_SCRIPT = "/sql/seed.sql";

    private static final List<String> DROP_ORDER =
            List.of("REGISTRATION", "USER_CREDENTIALS", "PROFILE", "CONFERENCE", "ACCOUNT");

    private DatabaseInitializer() {
    }

    public static void initializeIfNeeded() {
        try (Connection connection = Database.getConnection()) {
            if (tableExists(connection, "CONFERENCE")) {
                LOGGER.info("Database already initialized.");
                return;
            }
            LOGGER.info("Database is empty: creating schema and seed data.");
            runScripts(connection, false);
            LOGGER.info("Database created.");
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Could not initialize the database", e);
            throw new DataAccessException("Could not initialize the database: " + e.getMessage());
        }
    }

    public static void reset() {
        try (Connection connection = Database.getConnection()) {
            LOGGER.info("Resetting the database.");
            runScripts(connection, true);
            LOGGER.info("Database reset.");
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Could not reset the database", e);
            throw new DataAccessException("Could not reset the database: " + e.getMessage());
        }
    }

    private static void runScripts(Connection connection, boolean dropFirst) throws SQLException {
        List<String> schemaStatements = readStatements(SCHEMA_SCRIPT);
        List<String> seedStatements = readStatements(SEED_SCRIPT);

        boolean previousAutoCommit = connection.getAutoCommit();
        connection.setAutoCommit(false);
        try (Statement statement = connection.createStatement()) {
            if (dropFirst) {
                for (String table : DROP_ORDER) {
                    statement.execute("DROP TABLE IF EXISTS " + table);
                }
            }
            for (String sql : schemaStatements) {
                statement.execute(sql);
            }
            for (String sql : seedStatements) {
                statement.execute(sql);
            }
            connection.commit();
        } catch (SQLException | RuntimeException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(previousAutoCommit);
        }
    }

    private static boolean tableExists(Connection connection, String tableName) throws SQLException {
        String sql = "SELECT 1 FROM sqlite_master WHERE type = 'table' AND name = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, tableName);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private static List<String> readStatements(String resource) {
        try (InputStream in = DatabaseInitializer.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new DataAccessException(
                        "SQL script not found on the classpath: " + resource
                                + " (put it in src/main/resources/sql/)");
            }
            String script = new String(in.readAllBytes(), StandardCharsets.UTF_8)
                    .replace("\uFEFF", "");

            String withoutComments = script.lines()
                    .filter(line -> !line.trim().startsWith("--"))
                    .collect(Collectors.joining("\n"));

            return Arrays.stream(withoutComments.split(";"))
                    .map(String::trim)
                    .filter(sql -> !sql.isEmpty())
                    .filter(sql -> !sql.toUpperCase().startsWith("PRAGMA"))
                    .toList();
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Could not read " + resource, e);
            throw new DataAccessException("Could not read " + resource + ": " + e.getMessage());
        }
    }
}

