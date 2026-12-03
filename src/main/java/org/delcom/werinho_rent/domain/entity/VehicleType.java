package org.delcom.werinho_rent.domain.entity;

public enum VehicleType {
    BICYCLE("Sepeda"),
    MOTORCYCLE("Motor"),
    CAR("Mobil");

    private final String label;

    VehicleType(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
