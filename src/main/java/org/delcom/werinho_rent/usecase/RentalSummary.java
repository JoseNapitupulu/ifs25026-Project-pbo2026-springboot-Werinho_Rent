package org.delcom.werinho_rent.usecase;

/**
 * Ringkasan transaksi rental untuk kartu dashboard.
 */
public record RentalSummary(
        long totalRentals,
        long activeCount,
        long completedCount,
        long totalIncome) {
}
