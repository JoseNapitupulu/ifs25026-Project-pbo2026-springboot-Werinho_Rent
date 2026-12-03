package org.delcom.werinho_rent.adapter.ai;

import org.delcom.werinho_rent.domain.entity.AiGeneratedRental;
import org.delcom.werinho_rent.domain.entity.VehicleType;
import org.delcom.werinho_rent.domain.repository.IRentalAiService;

import java.time.LocalDate;
import java.util.List;

/**
 * Stub AI deterministik untuk unit test (tanpa jaringan).
 */
public class InMemoryRentalAiService implements IRentalAiService {

    private List<AiGeneratedRental> canned = defaultItems();

    public InMemoryRentalAiService() {
    }

    public InMemoryRentalAiService(List<AiGeneratedRental> canned) {
        this.canned = canned;
    }

    public void setCanned(List<AiGeneratedRental> canned) {
        this.canned = canned;
    }

    @Override
    public List<AiGeneratedRental> generateRentals(String prompt) {
        return canned;
    }

    private static List<AiGeneratedRental> defaultItems() {
        return List.of(
                new AiGeneratedRental("Sepeda Gunung", VehicleType.BICYCLE,
                        LocalDate.now(), 2, 100_000L, "Cocok untuk wisata ringan"),
                new AiGeneratedRental("Motor Bebek", VehicleType.MOTORCYCLE,
                        LocalDate.now(), 3, 225_000L, "Hemat bahan bakar"));
    }
}
