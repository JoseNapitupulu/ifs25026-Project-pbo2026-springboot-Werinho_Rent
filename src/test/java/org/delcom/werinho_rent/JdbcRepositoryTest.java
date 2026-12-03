package org.delcom.werinho_rent;

import org.delcom.werinho_rent.adapter.repository.JdbcRentalRepository;
import org.delcom.werinho_rent.adapter.repository.JdbcUserRepository;
import org.delcom.werinho_rent.adapter.repository.JdbcVehicleRepository;
import org.delcom.werinho_rent.adapter.repository.SchemaInitializer;
import org.delcom.werinho_rent.domain.entity.Rental;
import org.delcom.werinho_rent.domain.entity.RentalStatus;
import org.delcom.werinho_rent.domain.entity.Role;
import org.delcom.werinho_rent.domain.entity.User;
import org.delcom.werinho_rent.domain.entity.Vehicle;
import org.delcom.werinho_rent.domain.entity.VehicleType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;
import java.time.Instant;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JdbcRepositoryTest {

    private JdbcUserRepository userRepository;
    private JdbcVehicleRepository vehicleRepository;
    private JdbcRentalRepository rentalRepository;

    @BeforeEach
    void setUp() {
        DataSource dataSource = new DriverManagerDataSource(
                "jdbc:h2:mem:werinho_" + System.nanoTime() + ";DB_CLOSE_DELAY=-1", "sa", "");
        SchemaInitializer.initialize(dataSource);
        userRepository = new JdbcUserRepository(dataSource);
        vehicleRepository = new JdbcVehicleRepository(dataSource);
        rentalRepository = new JdbcRentalRepository(dataSource);
    }

    @Test
    void userCrudAndUsernameLookup() {
        User saved = userRepository.save(new User(0, "budi", "hash", "Budi", Role.USER, null));
        assertTrue(saved.id() > 0);
        assertTrue(userRepository.existsByUsername("budi"));
        assertEquals("Budi", userRepository.findById(saved.id()).orElseThrow().fullName());

        userRepository.save(saved.withFullName("Budi Updated"));
        assertEquals("Budi Updated", userRepository.findByUsername("budi").orElseThrow().fullName());

        userRepository.deleteById(saved.id());
        assertFalse(userRepository.findById(saved.id()).isPresent());
    }

    @Test
    void vehicleCrudFilters() {
        Vehicle saved = vehicleRepository.save(new Vehicle(0, "Avanza", VehicleType.CAR, "Toyota",
                "B1234", 300_000L, null, true, Instant.now()));
        assertTrue(saved.id() > 0);
        assertEquals(1, vehicleRepository.findByType(VehicleType.CAR).size());
        assertEquals(1, vehicleRepository.findByAvailable(true).size());

        vehicleRepository.save(saved.withAvailable(false));
        assertEquals(0, vehicleRepository.findByAvailable(true).size());
    }

    @Test
    void rentalJoinExposesUserAndVehicle() {
        User user = userRepository.save(new User(0, "budi", "hash", "Budi", Role.USER, null));
        Vehicle vehicle = vehicleRepository.save(new Vehicle(0, "Avanza", VehicleType.CAR, "Toyota",
                "B1234", 300_000L, null, true, Instant.now()));
        Rental saved = rentalRepository.save(new Rental(0, user.id(), null, vehicle.id(), null, null,
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 3), 3, 900_000L,
                RentalStatus.ACTIVE, null, Instant.now()));

        Rental loaded = rentalRepository.findById(saved.id()).orElseThrow();
        assertEquals("budi", loaded.username());
        assertEquals("Avanza", loaded.vehicleName());
        assertEquals(VehicleType.CAR, loaded.vehicleType());

        Rental updated = rentalRepository.save(loaded.withStatus(RentalStatus.COMPLETED));
        assertEquals(RentalStatus.COMPLETED, updated.status());
        assertEquals(RentalStatus.COMPLETED, rentalRepository.findByUserId(user.id()).get(0).status());
    }
}
