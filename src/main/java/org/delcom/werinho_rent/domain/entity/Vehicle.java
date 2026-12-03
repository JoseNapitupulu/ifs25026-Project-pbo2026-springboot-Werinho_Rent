package org.delcom.werinho_rent.domain.entity;

import java.time.Instant;

/**
 * Data master katalog kendaraan (sepeda, motor, mobil).
 * Satu kendaraan dapat dipakai berkali-kali pada transaksi {@link Rental}.
 */
public record Vehicle(
        int id,
        String name,
        VehicleType type,
        String brand,
        String plateNumber,
        long pricePerDay,
        String photoPath,
        boolean available,
        Instant createdAt) {

    public Vehicle withId(int newId) {
        return new Vehicle(newId, name, type, brand, plateNumber, pricePerDay, photoPath, available, createdAt);
    }

    public Vehicle withAvailable(boolean newAvailable) {
        return new Vehicle(id, name, type, brand, plateNumber, pricePerDay, photoPath, newAvailable, createdAt);
    }
}
