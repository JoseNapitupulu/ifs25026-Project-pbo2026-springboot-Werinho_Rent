package org.delcom.werinho_rent.adapter.repository;

import org.delcom.werinho_rent.domain.entity.Rental;
import org.delcom.werinho_rent.domain.entity.RentalStatus;
import org.delcom.werinho_rent.domain.entity.VehicleType;
import org.delcom.werinho_rent.domain.repository.IRentalRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import javax.sql.DataSource;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

/**
 * Implementasi JDBC transaksi rental (runtime PostgreSQL).
 */
public class JdbcRentalRepository implements IRentalRepository {

    private final JdbcTemplate jdbc;

    private static final String SELECT_JOIN = """
            SELECT r.id, r.user_id, u.username, r.vehicle_id, v.name AS vehicle_name,
                   v.type AS vehicle_type, r.start_date, r.end_date, r.duration_days,
                   r.total_price, r.status, r.proof_path, r.created_at
            FROM rentals r
            JOIN users u ON u.id = r.user_id
            JOIN vehicles v ON v.id = r.vehicle_id
            """;

    private static final RowMapper<Rental> MAPPER = (rs, rowNum) -> new Rental(
            rs.getInt("id"),
            rs.getInt("user_id"),
            rs.getString("username"),
            rs.getInt("vehicle_id"),
            rs.getString("vehicle_name"),
            VehicleType.valueOf(rs.getString("vehicle_type")),
            rs.getDate("start_date").toLocalDate(),
            rs.getDate("end_date").toLocalDate(),
            rs.getInt("duration_days"),
            rs.getLong("total_price"),
            RentalStatus.valueOf(rs.getString("status")),
            rs.getString("proof_path"),
            rs.getTimestamp("created_at").toInstant());

    public JdbcRentalRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
    }

    @Override
    public Rental save(Rental rental) {
        if (rental.id() <= 0) {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbc.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(
                        "INSERT INTO rentals (user_id, vehicle_id, start_date, end_date, duration_days, "
                                + "total_price, status, proof_path, created_at) "
                                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                        new String[]{"id"});
                ps.setInt(1, rental.userId());
                ps.setInt(2, rental.vehicleId());
                ps.setDate(3, Date.valueOf(rental.startDate()));
                ps.setDate(4, Date.valueOf(rental.endDate()));
                ps.setInt(5, rental.durationDays());
                ps.setLong(6, rental.totalPrice());
                ps.setString(7, rental.status().name());
                ps.setString(8, rental.proofPath());
                ps.setTimestamp(9, Timestamp.from(rental.createdAt()));
                return ps;
            }, keyHolder);
            return rental.withId(keyHolder.getKey().intValue());
        }
        jdbc.update("UPDATE rentals SET status = ?, proof_path = ? WHERE id = ?",
                rental.status().name(), rental.proofPath(), rental.id());
        return rental;
    }

    @Override
    public Optional<Rental> findById(Integer id) {
        List<Rental> result = jdbc.query(SELECT_JOIN + " WHERE r.id = ?", MAPPER, id);
        return result.stream().findFirst();
    }

    @Override
    public List<Rental> findAll() {
        return jdbc.query(SELECT_JOIN + " ORDER BY r.created_at DESC, r.id DESC", MAPPER);
    }

    @Override
    public void deleteById(Integer id) {
        jdbc.update("DELETE FROM rentals WHERE id = ?", id);
    }

    @Override
    public List<Rental> findByUserId(int userId) {
        return jdbc.query(SELECT_JOIN + " WHERE r.user_id = ? ORDER BY r.created_at DESC, r.id DESC",
                MAPPER, userId);
    }
}
