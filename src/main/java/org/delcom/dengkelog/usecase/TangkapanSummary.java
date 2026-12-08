package org.delcom.dengkelog.usecase;

import org.delcom.dengkelog.domain.entity.Tangkapan;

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
