package org.delcom.werinho_rent.domain;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Hash & verifikasi password memakai SHA-256 (hex).
 */
public final class PasswordHasher {

    private PasswordHasher() {
    }

    public static String hash(String raw) {
        return hash(raw, "SHA-256");
    }

    public static String hash(String raw, String algorithm) {
        try {
            MessageDigest digest = MessageDigest.getInstance(algorithm);
            byte[] bytes = digest.digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritma hash tidak tersedia: " + algorithm, e);
        }
    }

    public static boolean verify(String raw, String hash) {
        return hash(raw).equalsIgnoreCase(hash);
    }
}
