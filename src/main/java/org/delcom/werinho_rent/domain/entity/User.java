package org.delcom.werinho_rent.domain.entity;

public record User(
        int id,
        String username,
        String passwordHash,
        String fullName,
        Role role,
        String photoPath) {

    public User withId(int newId) {
        return new User(newId, username, passwordHash, fullName, role, photoPath);
    }

    public User withFullName(String newFullName) {
        return new User(id, username, passwordHash, newFullName, role, photoPath);
    }

    public User withPasswordHash(String newHash) {
        return new User(id, username, newHash, fullName, role, photoPath);
    }

    public User withPhotoPath(String newPhotoPath) {
        return new User(id, username, passwordHash, fullName, role, newPhotoPath);
    }
}
