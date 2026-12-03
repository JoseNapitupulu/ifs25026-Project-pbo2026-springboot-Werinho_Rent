package org.delcom.werinho_rent.domain.entity;

/**
 * Filter tipe kendaraan pada katalog.
 */
public enum VehicleTypeFilter {
    ALL("Semua"),
    BICYCLE("Sepeda"),
    MOTORCYCLE("Motor"),
    CAR("Mobil");

    private final String label;

    VehicleTypeFilter(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public boolean matches(Vehicle vehicle) {
        return this == ALL || vehicle.type().name().equals(this.name());
    }
}
