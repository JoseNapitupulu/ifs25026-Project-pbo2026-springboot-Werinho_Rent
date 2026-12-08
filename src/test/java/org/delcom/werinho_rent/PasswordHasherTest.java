package org.delcom.werinho_rent;

import org.delcom.werinho_rent.domain.PasswordHasher;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
