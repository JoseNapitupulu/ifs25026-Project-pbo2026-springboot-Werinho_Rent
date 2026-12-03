package org.delcom.werinho_rent.usecase;

import org.delcom.werinho_rent.domain.PasswordHasher;
import org.delcom.werinho_rent.domain.entity.Role;
import org.delcom.werinho_rent.domain.entity.User;
import org.delcom.werinho_rent.domain.exception.DomainException;
import org.delcom.werinho_rent.domain.exception.ValidationException;
import org.delcom.werinho_rent.domain.repository.IUserRepository;

/**
 * Proses bisnis autentikasi (tanpa komponen Vaadin).
 */
public class AuthUseCase {

    private final IUserRepository userRepository;

    public AuthUseCase(IUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User register(String username, String fullName, String password) throws DomainException {
        if (isBlank(username) || isBlank(fullName) || isBlank(password)) {
            throw new ValidationException("Username, nama lengkap, dan password wajib diisi.");
        }
        String trimmedUsername = username.trim();
        if (userRepository.existsByUsername(trimmedUsername)) {
            throw new ValidationException("Username sudah digunakan.");
        }
        User user = new User(0, trimmedUsername, PasswordHasher.hash(password),
                fullName.trim(), Role.USER, null);
        return userRepository.save(user);
    }

    public User login(String username, String password) throws DomainException {
        if (isBlank(username) || isBlank(password)) {
            throw new ValidationException("Username dan password wajib diisi.");
        }
        User user = userRepository.findByUsername(username.trim())
                .orElseThrow(() -> new ValidationException("Username atau password salah."));
        if (!PasswordHasher.verify(password, user.passwordHash())) {
            throw new ValidationException("Username atau password salah.");
        }
        return user;
    }

    public void ensureRootAdmin(String username, String password) throws DomainException {
        if (isBlank(username) || isBlank(password)) {
            return;
        }
        if (userRepository.findByUsername(username.trim()).isPresent()) {
            return;
        }
        User admin = new User(0, username.trim(), PasswordHasher.hash(password),
                "Administrator", Role.ADMIN, null);
        userRepository.save(admin);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
