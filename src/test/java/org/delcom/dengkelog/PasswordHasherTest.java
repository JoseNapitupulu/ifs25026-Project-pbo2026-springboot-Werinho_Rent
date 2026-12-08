package org.delcom.dengkelog;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.delcom.dengkelog.domain.PasswordHasher;

class PasswordHasherTest {

    @Test
    void hashIsDeterministic() {
        assertEquals(PasswordHasher.hash("rahasia"), PasswordHasher.hash("rahasia"));
    }

    @Test
    void hashIsSha256Hex() {
        assertEquals(64, PasswordHasher.hash("rahasia").length());
    }

    @Test
    void verifyAcceptsCorrectPassword() {
        assertTrue(PasswordHasher.verify("rahasia", PasswordHasher.hash("rahasia")));
    }

    @Test
    void verifyRejectsWrongPassword() {
        assertFalse(PasswordHasher.verify("salah", PasswordHasher.hash("rahasia")));
    }

    @Test
    void hashThrowsForUnknownAlgorithm() {
        assertThrows(IllegalStateException.class, () -> PasswordHasher.hash("rahasia", "UNKNOWN-ALGO"));
    }
}
