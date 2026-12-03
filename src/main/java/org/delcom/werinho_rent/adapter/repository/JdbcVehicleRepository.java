package org.delcom.werinho_rent.adapter.repository;

import org.delcom.werinho_rent.domain.entity.Vehicle;
import org.delcom.werinho_rent.domain.entity.VehicleType;
import org.delcom.werinho_rent.domain.repository.IVehicleRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import javax.sql.DataSource;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

/**
 * Implementasi JDBC katalog kendaraan (runtime PostgreSQL).
 */
public class JdbcVehicleRepository implements IVehicleRepository {

    private final JdbcTemplate jdbc;

    private static final RowMapper<Vehicle> MAPPER = (rs, rowNum) -> new Vehicle(
            rs.getInt("id"),
            rs.getString("name"),
            VehicleType.valueOf(rs.getString("type")),
            rs.getString("brand"),
            rs.getString("plate_number"),
            rs.getLong("price_per_day"),
            rs.getString("photo_path"),
            rs.getBoolean("available"),
            rs.getTimestamp("created_at").toInstant());

    public JdbcVehicleRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
    }

    @Override
    public Vehicle save(Vehicle vehicle) {
        if (vehicle.id() <= 0) {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbc.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(
                        "INSERT INTO vehicles (name, type, brand, plate_number, price_per_day, "
                                + "photo_path, available, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                        new String[]{"id"});
                ps.setString(1, vehicle.name());
                ps.setString(2, vehicle.type().name());
                ps.setString(3, vehicle.brand());
                ps.setString(4, vehicle.plateNumber());
                ps.setLong(5, vehicle.pricePerDay());
                ps.setString(6, vehicle.photoPath());
                ps.setBoolean(7, vehicle.available());
                ps.setTimestamp(8, Timestamp.from(vehicle.createdAt()));
                return ps;
            }, keyHolder);
            return vehicle.withId(keyHolder.getKey().intValue());
        }
        jdbc.update("UPDATE vehicles SET name = ?, type = ?, brand = ?, plate_number = ?, "
                        + "price_per_day = ?, photo_path = ?, available = ? WHERE id = ?",
                vehicle.name(), vehicle.type().name(), vehicle.brand(), vehicle.plateNumber(),
                vehicle.pricePerDay(), vehicle.photoPath(), vehicle.available(), vehicle.id());
        return vehicle;
    }

    @Override
    public Optional<Vehicle> findById(Integer id) {
        List<Vehicle> result = jdbc.query("SELECT * FROM vehicles WHERE id = ?", MAPPER, id);
        return result.stream().findFirst();
    }

    @Override
    public List<Vehicle> findAll() {
        return jdbc.query("SELECT * FROM vehicles ORDER BY created_at DESC, id DESC", MAPPER);
    }

    @Override
    public void deleteById(Integer id) {
        jdbc.update("DELETE FROM vehicles WHERE id = ?", id);
    }

    @Override
    public List<Vehicle> findByType(VehicleType type) {
        return jdbc.query("SELECT * FROM vehicles WHERE type = ? ORDER BY created_at DESC, id DESC",
                MAPPER, type.name());
    }

    @Override
    public List<Vehicle> findByAvailable(boolean available) {
        return jdbc.query("SELECT * FROM vehicles WHERE available = ? ORDER BY created_at DESC, id DESC",
                MAPPER, available);
    }
}
