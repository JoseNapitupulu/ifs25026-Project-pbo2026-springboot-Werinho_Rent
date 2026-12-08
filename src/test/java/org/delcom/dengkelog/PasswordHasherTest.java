package org.delcom.dengkelog;

import org.delcom.dengkelog.domain.PasswordHasher;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordHasherTest {

    @Test
    void hashUsesSaltedBcrypt() {
        String first = PasswordHasher.hash("rahasia123");
        String second = PasswordHasher.hash("rahasia123");
        assertNotEquals(first, second);
        assertTrue(PasswordHasher.isBcryptHash(first));
    }

    @Test
    void verifyAcceptsCorrectPassword() {
        assertTrue(PasswordHasher.verify("rahasia123", PasswordHasher.hash("rahasia123")));
    }

    @Test
    void verifyRejectsWrongOrNullHash() {
        assertFalse(PasswordHasher.verify("salah123", PasswordHasher.hash("rahasia123")));
        assertFalse(PasswordHasher.verify("rahasia123", null));
    }

    @Test
    void detectsBcryptPrefixes() {
        assertTrue(PasswordHasher.isBcryptHash("$2a$10$example"));
        assertTrue(PasswordHasher.isBcryptHash("$2b$10$example"));
        assertTrue(PasswordHasher.isBcryptHash("$2y$10$example"));
        assertFalse(PasswordHasher.isBcryptHash("legacy-sha256-hex"));
        assertFalse(PasswordHasher.isBcryptHash(null));
    }
}
