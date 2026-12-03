package org.delcom.werinho_rent.domain.entity;

public enum RentalStatus {
    ACTIVE("Aktif"),
    COMPLETED("Selesai"),
    CANCELLED("Dibatalkan");

    private final String label;

    RentalStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
