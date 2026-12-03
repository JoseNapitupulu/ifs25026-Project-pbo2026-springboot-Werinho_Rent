package org.delcom.werinho_rent.domain.entity;

import java.time.LocalDate;

/**
 * Hasil rekomendasi AI sebelum disimpan menjadi {@link Rental}.
 * Kendaraan direkomendasikan dari katalog yang tersedia.
 */
public record AiGeneratedRental(
        String vehicleName,
        VehicleType vehicleType,
        LocalDate startDate,
        int durationDays,
        long estimatedTotalPrice,
        String notes) {
}
