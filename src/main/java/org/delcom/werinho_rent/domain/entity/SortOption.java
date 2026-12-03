package org.delcom.werinho_rent.domain.entity;

import java.util.Comparator;

/**
 * Opsi pengurutan untuk daftar rental (default: terbaru di atas).
 */
public enum SortOption {
    NEWEST_FIRST("Terbaru", Comparator.comparing(Rental::createdAt).reversed()),
    OLDEST_FIRST("Terlama", Comparator.comparing(Rental::createdAt)),
    PRICE_HIGH("Harga Tertinggi", Comparator.comparingLong(Rental::totalPrice).reversed()),
    PRICE_LOW("Harga Terendah", Comparator.comparingLong(Rental::totalPrice));

    private final String label;
    private final Comparator<Rental> comparator;

    SortOption(String label, Comparator<Rental> comparator) {
        this.label = label;
        this.comparator = comparator;
    }

    public String label() {
        return label;
    }

    public Comparator<Rental> comparator() {
        return comparator;
    }
}
