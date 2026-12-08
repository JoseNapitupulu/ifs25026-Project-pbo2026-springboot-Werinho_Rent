package org.delcom.dengkelog.domain;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Hash & verifikasi password memakai BCrypt (salted & adaptive).
 */
public final class PasswordHasher {

    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

    private PasswordHasher() {
    }

    public static String hash(String raw) {
        return ENCODER.encode(raw);
    }

    public static boolean verify(String raw, String hash) {
        return hash != null && ENCODER.matches(raw, hash);
    }

    public static boolean isBcryptHash(String hash) {
        return hash != null && (hash.startsWith("$2a$") || hash.startsWith("$2b$") || hash.startsWith("$2y$"));
    }
}
