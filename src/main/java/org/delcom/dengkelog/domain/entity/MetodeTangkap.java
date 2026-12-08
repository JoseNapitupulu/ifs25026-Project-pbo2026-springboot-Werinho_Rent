package org.delcom.dengkelog.domain.entity;

/**
 * Metode menangkap ikan di Danau Toba.
 */
public enum MetodeTangkap {
    PANCING("Pancing"),
    JARING("Jaring"),
    BUBU("Bubu");

    private final String label;

    MetodeTangkap(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
