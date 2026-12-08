package org.delcom.werinho_rent.adapter.storage;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.UUID;

/**
 * Menyimpan file unggahan ke folder UPLOAD_DIR dan mengembalikan nama file relatif
 * (dilayani pada path /uploads/&lt;nama&gt;).
 */
public class FileStorage {

    private final Path root;

    public FileStorage(String uploadDir) {
        this.root = Path.of(uploadDir).toAbsolutePath();
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new UncheckedIOException("Tidak bisa membuat folder upload", e);
        }
    }

    public String newName(String originalName) {
        return UUID.randomUUID() + extension(originalName);
    }

    public OutputStream openOutputStream(String storedName) throws IOException {
        return Files.newOutputStream(root.resolve(storedName));
    }

    public Path resolve(String storedName) {
        Path normalized = root.resolve(storedName).normalize();
        if (!normalized.startsWith(root)) {
            throw new IllegalArgumentException("Nama file tidak valid.");
        }
        return normalized;
    }

    public String store(String originalName, InputStream inputStream) throws IOException {
        String name = newName(originalName);
        Files.copy(inputStream, root.resolve(name));
        return name;
    }

    private String extension(String original) {
        if (original == null) {
            return "";
        }
        int dot = original.lastIndexOf('.');
        if (dot < 0) {
            return "";
        }
        return original.substring(dot).toLowerCase(Locale.ROOT);
    }
}
