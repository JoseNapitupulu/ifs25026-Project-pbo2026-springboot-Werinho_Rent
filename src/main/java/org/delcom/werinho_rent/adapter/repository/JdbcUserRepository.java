package org.delcom.werinho_rent.adapter.repository;

import org.delcom.werinho_rent.domain.entity.Role;
import org.delcom.werinho_rent.domain.entity.User;
import org.delcom.werinho_rent.domain.repository.IUserRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import javax.sql.DataSource;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Implementasi JDBC pengguna (runtime PostgreSQL).
 */
public class JdbcUserRepository implements IUserRepository {

    private final JdbcTemplate jdbc;

    private static final RowMapper<User> MAPPER = (rs, rowNum) -> new User(
            rs.getInt("id"),
            rs.getString("username"),
            rs.getString("password_hash"),
            rs.getString("full_name"),
            Role.valueOf(rs.getString("role")),
            rs.getString("photo_path"));

    public JdbcUserRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
    }

    @Override
    public User save(User user) {
        if (user.id() <= 0) {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbc.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(
                        "INSERT INTO users (username, password_hash, full_name, role, photo_path) "
                                + "VALUES (?, ?, ?, ?, ?)",
                        new String[]{"id"});
                ps.setString(1, user.username());
                ps.setString(2, user.passwordHash());
                ps.setString(3, user.fullName());
                ps.setString(4, user.role().name());
                ps.setString(5, user.photoPath());
                return ps;
            }, keyHolder);
            return user.withId(Objects.requireNonNull(keyHolder.getKey()).intValue());
        }
        jdbc.update("UPDATE users SET username = ?, password_hash = ?, full_name = ?, "
                        + "role = ?, photo_path = ? WHERE id = ?",
                user.username(), user.passwordHash(), user.fullName(),
                user.role().name(), user.photoPath(), user.id());
        return user;
    }

    @Override
    public Optional<User> findById(Integer id) {
        List<User> result = jdbc.query("SELECT * FROM users WHERE id = ?", MAPPER, id);
        return result.stream().findFirst();
    }

    @Override
    public List<User> findAll() {
        return jdbc.query("SELECT * FROM users ORDER BY id", MAPPER);
    }

    @Override
    public void deleteById(Integer id) {
        jdbc.update("DELETE FROM users WHERE id = ?", id);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        List<User> result = jdbc.query("SELECT * FROM users WHERE username = ?", MAPPER, username);
        return result.stream().findFirst();
    }

    @Override
    public boolean existsByUsername(String username) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM users WHERE username = ?", Integer.class, username);
        return Objects.requireNonNullElse(count, 0) > 0;
    }
}
