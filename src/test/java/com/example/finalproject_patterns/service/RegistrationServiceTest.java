
package com.example.finalproject_patterns.service;

import com.example.finalproject_patterns.Database;
import com.example.finalproject_patterns.models.Role;
import com.example.finalproject_patterns.models.User;
import com.example.finalproject_patterns.exception.ServiceException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

class RegistrationServiceTest {

    @TempDir
    Path tempDir;

    private User participant;
    private User admin;
    private int conferenceId;

    @BeforeEach
    void setUp() throws Exception {
        Path database = tempDir.resolve("test.db");
        System.setProperty("db.url", "jdbc:sqlite:" + database);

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

            stmt.executeUpdate(
                    "INSERT INTO ACCOUNT(role) VALUES('PARTICIPANT')"
            );

            stmt.executeUpdate(
                    "INSERT INTO ACCOUNT(role) VALUES('ADMIN')"
            );

            participant = new User(
                    1, "Test Participant", 20,
                    Role.PARTICIPANT, "participant@test.com"
            );

            admin = new User(
                    2, "Test Admin", 30,
                    Role.ADMIN, "admin@test.com"
            );

            stmt.executeUpdate("""
                INSERT INTO CONFERENCE
                (title, capacity, start_datetime, end_datetime, venue)
                VALUES
                ('Test Conference', 10,
                '2027-05-01 10:00:00',
                '2027-05-01 12:00:00',
                'Test Venue')
            """);

            try (var rs = stmt.executeQuery(
                    "SELECT last_insert_rowid()")) {
                rs.next();
                conferenceId = rs.getInt(1);
            }
        }
    }

    @Test
    void register() throws Exception {

        var registration =
                RegistrationService.register(
                        participant, conferenceId
                );

        assertNotNull(registration);
        assertEquals(
                "CONFIRMED",
                registration.getStatus()
        );
        assertEquals(
                participant.getAccountId(),
                registration.getAccountId()
        );
    }

    @Test
    void registerDuplicate() {

        RegistrationService.register(
                participant, conferenceId
        );

        ServiceException exception = assertThrows(
                ServiceException.class,
                () -> RegistrationService.register(
                        participant, conferenceId
                )
        );

        assertEquals(
                "error.alreadyRegistered",
                exception.getMessage()
        );
    }

    @Test
    void cancel() throws Exception {

        RegistrationService.register(
                participant, conferenceId
        );

        RegistrationService service =
                new RegistrationService();

        assertDoesNotThrow(
                () -> service.cancel(participant, conferenceId)
        );

        assertThrows(
                ServiceException.class,
                () -> service.cancel(participant, conferenceId)
        );
    }

    @Test
    void cancelAsAdmin() throws Exception {

        RegistrationService.register(
                participant, conferenceId
        );

        RegistrationService service =
                new RegistrationService();

        assertDoesNotThrow(
                () -> service.cancelAsAdmin(
                        admin, participant, conferenceId
                )
        );
    }

    @Test
    void cancelAsAdminWithoutAdminPermission() {

        RegistrationService service =
                new RegistrationService();

        assertThrows(
                ServiceException.class,
                () -> service.cancelAsAdmin(
                        participant, participant, conferenceId
                )
        );
    }

    @Test
    void cancelWithNullUser() {

        RegistrationService service =
                new RegistrationService();

        assertThrows(
                ServiceException.class,
                () -> service.cancel(null, conferenceId)
        );
    }
}
