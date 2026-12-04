package com.example.finalproject_patterns.models;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CredentialTest {

    private Credential credential;

    @BeforeEach
    void setUp() {
        credential = new Credential(7, "alice@example.com", "hashed_password_123");
    }

    @Test
    void getAccountId() {
        assertEquals(7, credential.getAccountId());
    }

    @Test
    void getEmail() {
        assertEquals("alice@example.com", credential.getEmail());
    }

    @Test
    void getPasswordHash() {
        assertEquals("hashed_password_123", credential.getPasswordHash());
    }
}