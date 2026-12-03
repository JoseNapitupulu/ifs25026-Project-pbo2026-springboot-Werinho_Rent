package org.delcom.werinho_rent.domain.entity;

/**
 * Filter status rental.
 */
public enum RentalStatusFilter {
    ALL("Semua"),
    ACTIVE("Aktif"),
    COMPLETED("Selesai"),
    CANCELLED("Dibatalkan");

    private final String label;

    RentalStatusFilter(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public boolean matches(Rental rental) {
        return this == ALL || rental.status().name().equals(this.name());
    }
}
