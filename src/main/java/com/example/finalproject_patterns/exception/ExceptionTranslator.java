package com.example.finalproject_patterns.exception;

import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class ExceptionTranslator {

    private static final Logger LOGGER = Logger.getLogger(ExceptionTranslator.class.getName());

    private static final int SQLITE_CONSTRAINT = 19;

    private ExceptionTranslator() {
    }

    public static RuntimeException translate(String action, SQLException e) {
        String message = e.getMessage() == null ? "" : e.getMessage().toLowerCase();
        boolean constraint = (e.getErrorCode() & 0xFF) == SQLITE_CONSTRAINT
                || message.contains("constraint");

        if (constraint) {
            LOGGER.log(Level.WARNING, "Constraint violation while " + action, e);
            return new ConstraintViolationException("Constraint violation while " + action);
        }
        LOGGER.log(Level.SEVERE, "Database error while " + action);
        return new DataAccessException("Database error while " + action);
    }
}
