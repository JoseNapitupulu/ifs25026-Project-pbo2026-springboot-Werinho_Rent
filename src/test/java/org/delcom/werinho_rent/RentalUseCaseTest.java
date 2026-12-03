package org.delcom.werinho_rent;

import org.delcom.werinho_rent.adapter.repository.InMemoryRentalRepository;
import org.delcom.werinho_rent.adapter.repository.InMemoryVehicleRepository;
import org.delcom.werinho_rent.domain.entity.Rental;
import org.delcom.werinho_rent.domain.entity.RentalStatus;
import org.delcom.werinho_rent.domain.entity.Role;
import org.delcom.werinho_rent.domain.entity.SortOption;
import org.delcom.werinho_rent.domain.entity.User;
import org.delcom.werinho_rent.domain.entity.Vehicle;
import org.delcom.werinho_rent.domain.entity.VehicleType;
import org.delcom.werinho_rent.domain.exception.ValidationException;
import org.delcom.werinho_rent.usecase.RentalSummary;
import org.delcom.werinho_rent.usecase.RentalUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RentalUseCaseTest {

    private InMemoryVehicleRepository vehicleRepository;
    private InMemoryRentalRepository rentalRepository;
    private RentalUseCase rentalUseCase;

    private final User user = new User(1, "budi", "hash", "Budi", Role.USER, null);
    private final User other = new User(2, "andi", "hash", "Andi", Role.USER, null);
    private final User admin = new User(3, "admin", "hash", "Admin", Role.ADMIN, null);

    @BeforeEach
    void setUp() {
        vehicleRepository = new InMemoryVehicleRepository();
        rentalRepository = new InMemoryRentalRepository();
        rentalUseCase = new RentalUseCase(rentalRepository, vehicleRepository);
    }

    private Vehicle newVehicle() {
        return vehicleRepository.save(new Vehicle(0, "Beat", VehicleType.MOTORCYCLE, "Honda",
                "B1234", 80_000L, null, true, Instant.now()));
    }

    @Test
    void createComputesTotalAndBlocksVehicle() throws Exception {
        Vehicle vehicle = newVehicle();
        LocalDate start = LocalDate.of(2026, 1, 1);
        Rental rental = rentalUseCase.create(user, vehicle.id(), start, start.plusDays(2), null);

        assertEquals(3, rental.durationDays());
        assertEquals(240_000L, rental.totalPrice());
        assertEquals(RentalStatus.ACTIVE, rental.status());
        assertFalse(vehicleRepository.findById(vehicle.id()).orElseThrow().available());
    }

    @Test
    void createRejectsUnavailableVehicle() throws Exception {
        Vehicle vehicle = newVehicle();
        vehicleRepository.save(vehicle.withAvailable(false));
        assertThrows(ValidationException.class,
                () -> rentalUseCase.create(user, vehicle.id(), LocalDate.now(),
                        LocalDate.now().plusDays(1), null));
    }

    @Test
    void createRejectsEndBeforeStart() throws Exception {
        Vehicle vehicle = newVehicle();
        LocalDate start = LocalDate.of(2026, 1, 5);
        assertThrows(ValidationException.class,
                () -> rentalUseCase.create(user, vehicle.id(), start, start.minusDays(1), null));
    }

    @Test
    void completeRestoresVehicleAvailability() throws Exception {
        Vehicle vehicle = newVehicle();
        Rental rental = rentalUseCase.create(user, vehicle.id(), LocalDate.now(),
                LocalDate.now().plusDays(1), null);
        rentalUseCase.complete(user, rental.id());
        assertEquals(RentalStatus.COMPLETED, rentalUseCase.get(rental.id()).status());
        assertTrue(vehicleRepository.findById(vehicle.id()).orElseThrow().available());
    }

    @Test
    void cancelByNonOwnerThrows() throws Exception {
        Vehicle vehicle = newVehicle();
        Rental rental = rentalUseCase.create(user, vehicle.id(), LocalDate.now(),
                LocalDate.now().plusDays(1), null);
        assertThrows(ValidationException.class, () -> rentalUseCase.cancel(other, rental.id()));
    }

    @Test
    void adminCanCancelOtherRental() throws Exception {
        Vehicle vehicle = newVehicle();
        Rental rental = rentalUseCase.create(user, vehicle.id(), LocalDate.now(),
                LocalDate.now().plusDays(1), null);
        rentalUseCase.cancel(admin, rental.id());
        assertEquals(RentalStatus.CANCELLED, rentalUseCase.get(rental.id()).status());
    }

    @Test
    void listForUserReturnsOnlyOwnRentalsSorted() throws Exception {
        Vehicle v1 = newVehicle();
        Rental first = rentalUseCase.create(user, v1.id(), LocalDate.now(),
                LocalDate.now().plusDays(1), null);
        Vehicle v2 = vehicleRepository.save(new Vehicle(0, "Avanza", VehicleType.CAR, null, null,
                300_000L, null, true, Instant.now()));
        rentalUseCase.create(other, v2.id(), LocalDate.now(), LocalDate.now().plusDays(1), null);

        List<Rental> mine = rentalUseCase.listForUser(user.id(), null, null, SortOption.NEWEST_FIRST);
        assertEquals(1, mine.size());
        assertEquals(first.id(), mine.get(0).id());
    }

    @Test
    void summarizeComputesIncomeAndCounts() throws Exception {
        Vehicle v1 = newVehicle();
        Rental rental = rentalUseCase.create(user, v1.id(), LocalDate.now(),
                LocalDate.now().plusDays(1), null);
        rentalUseCase.complete(user, rental.id());
        Vehicle v2 = vehicleRepository.save(new Vehicle(0, "Sepeda", VehicleType.BICYCLE, null,
                null, 30_000L, null, true, Instant.now()));
        Rental active = rentalUseCase.create(user, v2.id(), LocalDate.now(),
                LocalDate.now().plusDays(1), null);

        RentalSummary summary = rentalUseCase.summarize(List.of(
                rentalUseCase.get(rental.id()), rentalUseCase.get(active.id())));
        assertEquals(2, summary.totalRentals());
        assertEquals(1, summary.activeCount());
        assertEquals(1, summary.completedCount());
        assertEquals(220_000L, summary.totalIncome());
    }
}
