package org.delcom.werinho_rent.domain.entity;

import java.util.Comparator;

/**
 * Opsi pengurutan untuk katalog kendaraan.
 */
public enum VehicleSortOption {
    NEWEST_FIRST("Terbaru", Comparator.comparing(Vehicle::createdAt).reversed()),
    NAME_ASC("Nama (A-Z)", Comparator.comparing(Vehicle::name, String.CASE_INSENSITIVE_ORDER)),
    PRICE_LOW("Harga Terendah", Comparator.comparingLong(Vehicle::pricePerDay)),
    PRICE_HIGH("Harga Tertinggi", Comparator.comparingLong(Vehicle::pricePerDay).reversed());

    private final String label;
    private final Comparator<Vehicle> comparator;

    VehicleSortOption(String label, Comparator<Vehicle> comparator) {
        this.label = label;
        this.comparator = comparator;
    }

    public String label() {
        return label;
    }

    public Comparator<Vehicle> comparator() {
        return comparator;
    }
}
