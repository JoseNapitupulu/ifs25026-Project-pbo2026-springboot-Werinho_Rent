package org.delcom.werinho_rent.adapter.repository;

import org.delcom.werinho_rent.domain.entity.MetodeTangkap;
import org.delcom.werinho_rent.domain.entity.Tangkapan;
import org.delcom.werinho_rent.domain.repository.ITangkapanRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import javax.sql.DataSource;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Implementasi JDBC repositori tangkapan (runtime PostgreSQL, diuji dengan H2).
 */
public class JdbcTangkapanRepository implements ITangkapanRepository {

    private final JdbcTemplate jdbc;

    private static final RowMapper<Tangkapan> MAPPER = (rs, rowNum) -> new Tangkapan(
            rs.getInt("id"),
            rs.getInt("user_id"),
            rs.getString("jenis_ikan"),
            rs.getLong("berat_gram"),
            MetodeTangkap.valueOf(rs.getString("metode")),
            rs.getString("lokasi"),
            rs.getString("photo_path"),
            rs.getTimestamp("created_at").toLocalDateTime());

    public JdbcTangkapanRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
    }

    @Override
    public Tangkapan save(Tangkapan tangkapan) {
        if (tangkapan.id() <= 0) {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbc.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(
                        "INSERT INTO tangkapan (user_id, jenis_ikan, berat_gram, metode, lokasi, "
                                + "photo_path, created_at) VALUES (?, ?, ?, ?, ?, ?, ?)",
                        new String[]{"id"});
                ps.setInt(1, tangkapan.userId());
                ps.setString(2, tangkapan.jenisIkan());
                ps.setLong(3, tangkapan.beratGram());
                ps.setString(4, tangkapan.metode().name());
                ps.setString(5, tangkapan.lokasi());
                ps.setString(6, tangkapan.photoPath());
                ps.setTimestamp(7, Timestamp.valueOf(tangkapan.createdAt()));
                return ps;
            }, keyHolder);
            return tangkapan.withId(Objects.requireNonNull(keyHolder.getKey()).intValue());
        }
        jdbc.update("UPDATE tangkapan SET jenis_ikan = ?, berat_gram = ?, metode = ?, "
                        + "lokasi = ?, photo_path = ? WHERE id = ?",
                tangkapan.jenisIkan(), tangkapan.beratGram(), tangkapan.metode().name(),
                tangkapan.lokasi(), tangkapan.photoPath(), tangkapan.id());
        return tangkapan;
    }

    @Override
    public Optional<Tangkapan> findById(Integer id) {
        List<Tangkapan> result = jdbc.query("SELECT * FROM tangkapan WHERE id = ?", MAPPER, id);
        return result.stream().findFirst();
    }

    @Override
    public List<Tangkapan> findAll() {
        return jdbc.query("SELECT * FROM tangkapan ORDER BY created_at DESC, id DESC", MAPPER);
    }

    @Override
    public List<Tangkapan> findByUserId(int userId) {
        return jdbc.query(
                "SELECT * FROM tangkapan WHERE user_id = ? ORDER BY created_at DESC, id DESC",
                MAPPER, userId);
    }

    @Override
    public void deleteById(Integer id) {
        jdbc.update("DELETE FROM tangkapan WHERE id = ?", id);
    }
}
