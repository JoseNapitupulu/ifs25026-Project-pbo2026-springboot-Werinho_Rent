package org.delcom.werinho_rent.domain.entity;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Transaksi penyewaan kendaraan. Menyimpan penyewa (userId), kendaraan (vehicleId),
 * tanggal, durasi, harga, dan status.
 */
public record Rental(
        int id,
        int userId,
        String username,
        int vehicleId,
        String vehicleName,
        VehicleType vehicleType,
        LocalDate startDate,
        LocalDate endDate,
        int durationDays,
        long totalPrice,
        RentalStatus status,
        String proofPath,
        Instant createdAt) {

    public Rental withId(int newId) {
        return new Rental(newId, userId, username, vehicleId, vehicleName, vehicleType,
                startDate, endDate, durationDays, totalPrice, status, proofPath, createdAt);
    }

    public Rental withStatus(RentalStatus newStatus) {
        return new Rental(id, userId, username, vehicleId, vehicleName, vehicleType,
                startDate, endDate, durationDays, totalPrice, newStatus, proofPath, createdAt);
    }

    public Rental withProofPath(String newProofPath) {
        return new Rental(id, userId, username, vehicleId, vehicleName, vehicleType,
                startDate, endDate, durationDays, totalPrice, status, newProofPath, createdAt);
    }
}
