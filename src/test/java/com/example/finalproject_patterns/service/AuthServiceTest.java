
package com.example.finalproject_patterns.service;

import com.example.finalproject_patterns.Database;
import com.example.finalproject_patterns.exception.DataAccessException;
import com.example.finalproject_patterns.models.Role;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() throws Exception {

        Path database = tempDir.resolve("auth-test.db");

        System.setProperty(
                "db.url",
                "jdbc:sqlite:" + database
        );

        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement()) {

            String schema = new String(
                    getClass().getResourceAsStream(
                            "/sql/schema.sql"
                    ).readAllBytes()
            );

            for (String sql : schema.split(";")) {
                if (!sql.isBlank()) {
                    stmt.execute(sql);
                }
            }
        }
    }

    @Test
    void signUp() {

        var user = AuthService.signUp(
                "Test User",
                20,
                "test@test.com",
                "Password123"
        );

        assertNotNull(user);

        assertEquals("Test User", user.getFullName());

        assertEquals(20, user.getAge());

        assertEquals(
                Role.PARTICIPANT,
                user.getRole()
        );

        assertEquals(
                "test@test.com",
                user.getEmail()
        );
    }

    @Test
    void signUpDuplicateEmail() {

        AuthService.signUp(
                "Test User",
                20,
                "test@test.com",
                "Password123"
        );

        AuthService.AuthException exception =
                assertThrows(
                        AuthService.AuthException.class,
                        () -> AuthService.signUp(
                                "Another User",
                                25,
                                "test@test.com",
                                "AnotherPassword123"
                        )
                );

        assertEquals(
                "auth.emailExists",
                exception.getMessageKey()
        );
    }

    @Test
    void login() {

        AuthService.signUp(
                "Test User",
                20,
                "test@test.com",
                "Password123"
        );

        var user = AuthService.login(
                "test@test.com",
                "Password123"
        );

        assertNotNull(user);

        assertEquals(
                "test@test.com",
                user.getEmail()
        );
    }

    @Test
    void loginWrongPassword() {

        AuthService.signUp(
                "Test User",
                20,
                "test@test.com",
                "Password123"
        );

        AuthService.AuthException exception =
                assertThrows(
                        AuthService.AuthException.class,
                        () -> AuthService.login(
                                "test@test.com",
                                "WrongPassword"
                        )
                );

        assertEquals(
                "auth.wrongCredentials",
                exception.getMessageKey()
        );
    }

    @Test
    void loginUnknownEmail() {

        AuthService.AuthException exception =
                assertThrows(
                        AuthService.AuthException.class,
                        () -> AuthService.login(
                                "unknown@test.com",
                                "Password123"
                        )
                );

        assertEquals(
                "auth.wrongCredentials",
                exception.getMessageKey()
        );
    }
}
