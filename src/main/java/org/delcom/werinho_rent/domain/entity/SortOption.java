package org.delcom.werinho_rent.domain.entity;

import java.util.Comparator;

/**
 * Opsi pengurutan daftar tangkapan ikan (default: terbaru di atas).
 */
public enum SortOption {
    NEWEST_FIRST("Terbaru", Comparator.comparing(Tangkapan::createdAt).reversed()
            .thenComparing(Comparator.comparingInt(Tangkapan::id).reversed())),
    OLDEST_FIRST("Terlama", Comparator.comparing(Tangkapan::createdAt)
            .thenComparingInt(Tangkapan::id)),
    HEAVIEST_FIRST("Terberat", Comparator.comparingLong(Tangkapan::beratGram).reversed()
            .thenComparing(Comparator.comparingInt(Tangkapan::id).reversed())),
    LIGHTEST_FIRST("Teringan", Comparator.comparingLong(Tangkapan::beratGram)
            .thenComparingInt(Tangkapan::id)),
    NAME_ASC("Jenis Ikan (A-Z)", Comparator.comparing(Tangkapan::jenisIkan, String.CASE_INSENSITIVE_ORDER)
            .thenComparingInt(Tangkapan::id)),
    NAME_DESC("Jenis Ikan (Z-A)", Comparator.comparing(Tangkapan::jenisIkan, String.CASE_INSENSITIVE_ORDER).reversed()
            .thenComparing(Comparator.comparingInt(Tangkapan::id).reversed()));

    private final String label;
    private final Comparator<Tangkapan> comparator;

    SortOption(String label, Comparator<Tangkapan> comparator) {
        this.label = label;
        this.comparator = comparator;
    }

    public String label() {
        return label;
    }

    public Comparator<Tangkapan> comparator() {
        return comparator;
    }
}
