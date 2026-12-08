package org.delcom.dengkelog.domain.repository;

import java.util.Optional;

import org.delcom.dengkelog.domain.entity.User;

/**
 * Port penyimpanan pengguna.
 */
public interface IUserRepository extends IRepository<User, Integer> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);
}
