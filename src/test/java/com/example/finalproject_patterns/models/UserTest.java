package com.example.finalproject_patterns.models;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    private User participant;
    private User admin;

    @BeforeEach
    void setUp() {
        participant = new User(1, "Alice Tremblay", 28, Role.PARTICIPANT, "alice@example.com");
        admin = new User(2, "Bob Gagnon", 45, Role.ADMIN, "bob@example.com");
    }

    @Test
    void getAccountId() {
        assertEquals(1, participant.getAccountId());
        assertEquals(2, admin.getAccountId());
    }

    @Test
    void getFullName() {
        assertEquals("Alice Tremblay", participant.getFullName());
        assertEquals("Bob Gagnon", admin.getFullName());
    }

    @Test
    void getAge() {
        assertEquals(28, participant.getAge());
        assertEquals(45, admin.getAge());
    }

    @Test
    void getRole() {
        assertEquals(Role.PARTICIPANT, participant.getRole());
        assertEquals(Role.ADMIN, admin.getRole());
    }

    @Test
    void getEmail() {
        assertEquals("alice@example.com", participant.getEmail());
        assertEquals("bob@example.com", admin.getEmail());
    }

    @Test
    void isAdmin() {
        assertTrue(admin.isAdmin());
        assertFalse(participant.isAdmin());
    }
}