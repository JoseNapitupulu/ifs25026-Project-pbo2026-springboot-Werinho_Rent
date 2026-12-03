package org.delcom.werinho_rent;

import org.delcom.werinho_rent.adapter.ai.InMemoryRentalAiService;
import org.delcom.werinho_rent.adapter.repository.InMemoryRentalRepository;
import org.delcom.werinho_rent.adapter.repository.InMemoryVehicleRepository;
import org.delcom.werinho_rent.domain.entity.AiGeneratedRental;
import org.delcom.werinho_rent.domain.entity.Rental;
import org.delcom.werinho_rent.domain.entity.Role;
import org.delcom.werinho_rent.domain.entity.User;
import org.delcom.werinho_rent.domain.entity.Vehicle;
import org.delcom.werinho_rent.domain.entity.VehicleType;
import org.delcom.werinho_rent.domain.exception.DomainException;
import org.delcom.werinho_rent.domain.exception.ValidationException;
import org.delcom.werinho_rent.usecase.RentalAiUseCase;
import org.delcom.werinho_rent.usecase.RentalUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RentalAiUseCaseTest {

    private InMemoryVehicleRepository vehicleRepository;
    private InMemoryRentalAiService aiService;
    private RentalAiUseCase aiUseCase;

    private final User user = new User(1, "budi", "hash", "Budi", Role.USER, null);

    @BeforeEach
    void setUp() {
        vehicleRepository = new InMemoryVehicleRepository();
        vehicleRepository.save(new Vehicle(0, "Sepeda Gunung", VehicleType.BICYCLE, null, null,
                50_000L, null, true, Instant.now()));
        vehicleRepository.save(new Vehicle(0, "Motor Bebek", VehicleType.MOTORCYCLE, null, null,
                75_000L, null, true, Instant.now()));

        aiService = new InMemoryRentalAiService();
        RentalUseCase rentalUseCase = new RentalUseCase(new InMemoryRentalRepository(), vehicleRepository);
        aiUseCase = new RentalAiUseCase(aiService, vehicleRepository, rentalUseCase);
    }

    @Test
    void generateReturnsRecommendations() throws Exception {
        List<AiGeneratedRental> items = aiUseCase.generate("Saya mau sewa 2 hari");
        assertEquals(2, items.size());
    }

    @Test
    void generateRejectsBlankPrompt() {
        assertThrows(ValidationException.class, () -> aiUseCase.generate("  "));
    }

    @Test
    void saveGeneratedCreatesRentals() throws Exception {
        List<AiGeneratedRental> items = aiUseCase.generate("prompt");
        List<Rental> saved = aiUseCase.saveGenerated(user, items);
        assertEquals(2, saved.size());
    }

    @Test
    void saveGeneratedRejectsEmptyList() {
        assertThrows(ValidationException.class, () -> aiUseCase.saveGenerated(user, List.of()));
    }

    @Test
    void saveGeneratedRejectsUnknownVehicle() {
        aiService.setCanned(List.of(new AiGeneratedRental("Tidak Ada", VehicleType.CAR,
                LocalDate.now(), 1, 1000L, null)));
        assertThrows(DomainException.class,
                () -> aiUseCase.saveGenerated(user, aiService.generateRentals("x")));
    }
}
