package org.delcom.werinho_rent.usecase;

import org.delcom.werinho_rent.domain.entity.AiGeneratedRental;
import org.delcom.werinho_rent.domain.entity.Rental;
import org.delcom.werinho_rent.domain.entity.User;
import org.delcom.werinho_rent.domain.entity.Vehicle;
import org.delcom.werinho_rent.domain.exception.DomainException;
import org.delcom.werinho_rent.domain.exception.ValidationException;
import org.delcom.werinho_rent.domain.repository.IRentalAiService;
import org.delcom.werinho_rent.domain.repository.IVehicleRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Proses bisnis integrasi AI: rekomendasi rental dari katalog, lalu simpan menjadi transaksi.
 */
public class RentalAiUseCase {

    private final IRentalAiService aiService;
    private final IVehicleRepository vehicleRepository;
    private final RentalUseCase rentalUseCase;

    public RentalAiUseCase(IRentalAiService aiService, IVehicleRepository vehicleRepository,
                           RentalUseCase rentalUseCase) {
        this.aiService = aiService;
        this.vehicleRepository = vehicleRepository;
        this.rentalUseCase = rentalUseCase;
    }

    public List<AiGeneratedRental> generate(String prompt) throws DomainException {
        if (prompt == null || prompt.isBlank()) {
            throw new ValidationException("Prompt AI wajib diisi.");
        }
        List<Vehicle> available = vehicleRepository.findByAvailable(true);
        StringBuilder context = new StringBuilder();
        context.append("Katalog kendaraan tersedia:\n");
        if (available.isEmpty()) {
            context.append("(tidak ada kendaraan tersedia)\n");
        } else {
            for (Vehicle vehicle : available) {
                context.append("- ").append(vehicle.name())
                        .append(" (").append(vehicle.type().label()).append("), Rp ")
                        .append(vehicle.pricePerDay()).append("/hari\n");
            }
        }
        context.append("\nPermintaan penyewa: ").append(prompt.trim());
        return aiService.generateRentals(context.toString());
    }

    public List<Rental> saveGenerated(User actor, List<AiGeneratedRental> items) throws DomainException {
        if (items == null || items.isEmpty()) {
            throw new ValidationException("Tidak ada rekomendasi untuk disimpan.");
        }
        List<Rental> saved = new ArrayList<>();
        for (AiGeneratedRental item : items) {
            Vehicle vehicle = resolveVehicle(item);
            LocalDate start = item.startDate() != null ? item.startDate() : LocalDate.now();
            int duration = Math.max(1, item.durationDays());
            LocalDate end = start.plusDays(duration - 1L);
            saved.add(rentalUseCase.create(actor, vehicle.id(), start, end, null));
        }
        return saved;
    }

    private Vehicle resolveVehicle(AiGeneratedRental item) throws DomainException {
        if (item.vehicleName() != null && !item.vehicleName().isBlank()) {
            String needle = item.vehicleName().trim().toLowerCase(Locale.ROOT);
            for (Vehicle vehicle : vehicleRepository.findByAvailable(true)) {
                if (vehicle.name().toLowerCase(Locale.ROOT).equals(needle)) {
                    return vehicle;
                }
            }
        }
        if (item.vehicleType() != null) {
            for (Vehicle vehicle : vehicleRepository.findByType(item.vehicleType())) {
                if (vehicle.available()) {
                    return vehicle;
                }
            }
        }
        throw new ValidationException("Kendaraan rekomendasi AI tidak ada di katalog: "
                + item.vehicleName());
    }
}
