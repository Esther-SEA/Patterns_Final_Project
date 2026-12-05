
package com.example.finalproject_patterns.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {

    @Test
    void hash() {

        String password = "MyPassword123";

        String hashedPassword =
                PasswordHasher.hash(password);

        assertNotNull(hashedPassword);

        assertTrue(
                hashedPassword.startsWith("pbkdf2_sha256$")
        );

        assertNotEquals(password, hashedPassword);
    }

    @Test
    void verify() {

        String password = "MyPassword123";

        String hashedPassword =
                PasswordHasher.hash(password);

        assertTrue(
                PasswordHasher.verify(password, hashedPassword)
        );
    }

    @Test
    void verifyWrongPassword() {

        String hashedPassword =
                PasswordHasher.hash("MyPassword123");

        assertFalse(
                PasswordHasher.verify(
                        "WrongPassword",
                        hashedPassword
                )
        );
    }

    @Test
    void verifyInvalidHash() {

        assertFalse(
                PasswordHasher.verify(
                        "MyPassword123",
                        "invalid_hash"
                )
        );
    }

    @Test
    void hashProducesDifferentHashes() {

        String password = "MyPassword123";

        String hash1 = PasswordHasher.hash(password);
        String hash2 = PasswordHasher.hash(password);

        assertNotEquals(hash1, hash2);

        assertTrue(
                PasswordHasher.verify(password, hash1)
        );

        assertTrue(
                PasswordHasher.verify(password, hash2)
        );
    }
}
