package org.delcom.werinho_rent;

import org.delcom.werinho_rent.adapter.repository.InMemoryVehicleRepository;
import org.delcom.werinho_rent.domain.entity.VehicleSortOption;
import org.delcom.werinho_rent.domain.entity.VehicleType;
import org.delcom.werinho_rent.domain.entity.VehicleTypeFilter;
import org.delcom.werinho_rent.domain.exception.EntityNotFoundException;
import org.delcom.werinho_rent.domain.exception.ValidationException;
import org.delcom.werinho_rent.usecase.VehicleUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VehicleUseCaseTest {

    private VehicleUseCase vehicleUseCase;

    @BeforeEach
    void setUp() {
        vehicleUseCase = new VehicleUseCase(new InMemoryVehicleRepository());
    }

    @Test
    void createAndGet() throws Exception {
        var vehicle = vehicleUseCase.create("Sepeda Gunung", VehicleType.BICYCLE, "Polygon", null,
                50_000L, null);
        assertTrue(vehicle.id() > 0);
        assertEquals("Sepeda Gunung", vehicleUseCase.get(vehicle.id()).name());
    }

    @Test
    void createRejectsInvalidPrice() {
        assertThrows(ValidationException.class,
                () -> vehicleUseCase.create("X", VehicleType.CAR, null, null, 0, null));
    }

    @Test
    void createRejectsMissingName() {
        assertThrows(ValidationException.class,
                () -> vehicleUseCase.create("  ", VehicleType.CAR, null, null, 10, null));
    }

    @Test
    void listFiltersAndSorts() throws Exception {
        vehicleUseCase.create("Avanza", VehicleType.CAR, null, null, 300_000, null);
        vehicleUseCase.create("Beat", VehicleType.MOTORCYCLE, null, null, 80_000, null);
        vehicleUseCase.create("Sepeda", VehicleType.BICYCLE, null, null, 30_000, null);

        List<?> cars = vehicleUseCase.list(null, VehicleTypeFilter.CAR, null);
        assertEquals(1, cars.size());

        List<?> all = vehicleUseCase.list(null, VehicleTypeFilter.ALL, VehicleSortOption.PRICE_LOW);
        assertEquals(3, all.size());
    }

    @Test
    void searchByKeyword() throws Exception {
        vehicleUseCase.create("Avanza", VehicleType.CAR, "Toyota", "B1234", 300_000, null);
        assertEquals(1, vehicleUseCase.list("toyota", VehicleTypeFilter.ALL, null).size());
    }

    @Test
    void updateAndToggleAvailability() throws Exception {
        var vehicle = vehicleUseCase.create("Beat", VehicleType.MOTORCYCLE, null, null, 80_000, null);
        vehicleUseCase.setAvailable(vehicle.id(), false);
        assertTrue(vehicleUseCase.listAvailable().isEmpty());
        vehicleUseCase.update(vehicle.id(), "Beat Deluxe", VehicleType.MOTORCYCLE, null, null,
                90_000, true, null);
        assertEquals("Beat Deluxe", vehicleUseCase.get(vehicle.id()).name());
    }

    @Test
    void deleteRemovesVehicle() throws Exception {
        var vehicle = vehicleUseCase.create("X", VehicleType.CAR, null, null, 10, null);
        vehicleUseCase.delete(vehicle.id());
        assertThrows(EntityNotFoundException.class, () -> vehicleUseCase.get(vehicle.id()));
    }

    @Test
    void getMissingThrows() {
        assertThrows(EntityNotFoundException.class, () -> vehicleUseCase.get(999));
    }
}
