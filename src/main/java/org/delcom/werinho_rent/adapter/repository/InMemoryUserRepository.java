package org.delcom.werinho_rent.adapter.repository;

import org.delcom.werinho_rent.domain.entity.User;
import org.delcom.werinho_rent.domain.repository.IUserRepository;

import java.util.Optional;

/**
 * Implementasi in-memory pengguna (unit test).
 */
public class InMemoryUserRepository extends InMemoryRepository<User>
        implements IUserRepository {

    @Override
    protected int idOf(User entity) {
        return entity.id();
    }

    @Override
    protected User withId(User entity, int id) {
        return entity.withId(id);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return findAll().stream()
                .filter(u -> u.username().equalsIgnoreCase(username))
                .findFirst();
    }

    @Override
    public boolean existsByUsername(String username) {
        return findByUsername(username).isPresent();
    }
}
