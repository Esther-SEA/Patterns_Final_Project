package com.example.finalproject_patterns.models;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RegistrationTest {

    private Registration registration;

    @BeforeEach
    void setUp() {
        registration = new Registration(
                10,
                3,
                5,
                RegistrationStatus.CONFIRMED.name(),
                "2026-05-01 12:30",
                null
        );
    }

    @Test
    void getRegistrationId() {
        assertEquals(10, registration.getRegistrationId());
    }

    @Test
    void getAccountId() {
        assertEquals(3, registration.getAccountId());
    }

    @Test
    void getConferenceId() {
        assertEquals(5, registration.getConferenceId());
    }

    @Test
    void getStatus() {
        assertEquals("CONFIRMED", registration.getStatus());
    }

    @Test
    void getRegistrationDate() {
        assertEquals("2026-05-01 12:30", registration.getRegistrationDate());
    }

    @Test
    void getWaitlistPosition() {
        assertNull(registration.getWaitlistPosition());

        Registration waitlisted = new Registration(
                11,
                4,
                5,
                RegistrationStatus.WAITLISTED.name(),
                "2026-05-02 09:00",
                2
        );
        assertEquals(2, waitlisted.getWaitlistPosition());
    }

    @Test
    void setStatus() {
        registration.setStatus(RegistrationStatus.WAITLISTED.name());
        assertEquals("WAITLISTED", registration.getStatus());

        registration.setStatus(RegistrationStatus.CONFIRMED.name());
        assertEquals("CONFIRMED", registration.getStatus());
    }

    @Test
    void setWaitlistPosition() {
        registration.setWaitlistPosition(4);
        assertEquals(4, registration.getWaitlistPosition());

        registration.setWaitlistPosition(null);
        assertNull(registration.getWaitlistPosition());
    }

    @Test
    void settersDoNotChangeOtherFields() {
        registration.setStatus("WAITLISTED");
        registration.setWaitlistPosition(1);

        assertEquals(10, registration.getRegistrationId());
        assertEquals(3, registration.getAccountId());
        assertEquals(5, registration.getConferenceId());
        assertEquals("2026-05-01 12:30", registration.getRegistrationDate());
    }
}