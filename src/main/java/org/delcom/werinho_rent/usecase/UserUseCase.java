package org.delcom.werinho_rent.usecase;

import org.delcom.werinho_rent.domain.entity.User;
import org.delcom.werinho_rent.domain.exception.DomainException;
import org.delcom.werinho_rent.domain.exception.EntityNotFoundException;
import org.delcom.werinho_rent.domain.exception.ValidationException;
import org.delcom.werinho_rent.domain.PasswordHasher;
import org.delcom.werinho_rent.domain.repository.IUserRepository;

import java.util.List;

/**
 * Proses bisnis pengelolaan akun (profil).
 */
public class UserUseCase {

    private final IUserRepository userRepository;

    public UserUseCase(IUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<User> listUsers() {
        return userRepository.findAll();
    }

    public User getUser(int id) throws DomainException {
        return userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Pengguna tidak ditemukan."));
    }

    public User updateFullName(int id, String fullName) throws DomainException {
        if (fullName == null || fullName.isBlank()) {
            throw new ValidationException("Nama lengkap wajib diisi.");
        }
        User user = getUser(id);
        return userRepository.save(user.withFullName(fullName.trim()));
    }

    public User updatePassword(int id, String newPassword) throws DomainException {
        if (newPassword == null || newPassword.isBlank()) {
            throw new ValidationException("Password baru wajib diisi.");
        }
        User user = getUser(id);
        return userRepository.save(user.withPasswordHash(PasswordHasher.hash(newPassword)));
    }

    public User updatePhoto(int id, String photoPath) throws DomainException {
        User user = getUser(id);
        return userRepository.save(user.withPhotoPath(photoPath));
    }
}
