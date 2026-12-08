package org.delcom.werinho_rent.usecase;

import org.delcom.werinho_rent.domain.entity.Tangkapan;

/**
 * Ringkasan statistik tangkapan ikan untuk kartu ringkasan.
 */
public record TangkapanSummary(
        int totalCount,
        long totalBeratGram,
        double rataRataBeratGram,
        Tangkapan terberat,
        long pancingCount,
        long jaringCount,
        long bubuCount) {
}
