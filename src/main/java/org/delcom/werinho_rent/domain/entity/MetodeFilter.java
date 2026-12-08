package org.delcom.werinho_rent.domain.entity;

/**
 * Opsi filter daftar tangkapan berdasarkan metode menangkap.
 */
public enum MetodeFilter {
    ALL("Semua Metode", null),
    PANCING("Pancing", MetodeTangkap.PANCING),
    JARING("Jaring", MetodeTangkap.JARING),
    BUBU("Bubu", MetodeTangkap.BUBU);

    private final String label;
    private final MetodeTangkap target;

    MetodeFilter(String label, MetodeTangkap target) {
        this.label = label;
        this.target = target;
    }

    public String label() {
        return label;
    }

    public boolean matches(Tangkapan tangkapan) {
        return target == null || tangkapan.metode() == target;
    }
}
