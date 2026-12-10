package org.delcom.dengkelog;

import org.delcom.dengkelog.adapter.presenter.TangkapanPresenter;
import org.delcom.dengkelog.domain.entity.MetodeTangkap;
import org.delcom.dengkelog.domain.entity.Tangkapan;
import org.delcom.dengkelog.usecase.TangkapanSummary;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TangkapanPresenterTest {

    private final TangkapanPresenter presenter = new TangkapanPresenter();

    @Test
    void formatsRowWeightAndSummaryMatchingDesign() {
        Tangkapan tangkapan = new Tangkapan(
                3, 1, "Ikan Mas", 1250L, MetodeTangkap.PANCING, "Balige",
                null, LocalDateTime.of(2026, 5, 1, 8, 30));

        assertEquals("1,250 g (1.25 kg)", presenter.formatWeight(1250L));
        assertEquals("1.25 kg", presenter.formatKg(1250L));
        assertEquals("0.69 kg", presenter.formatKg(692.85));
        assertEquals("[3] Ikan Mas | 1,250 g (1.25 kg) | [Pancing] | Balige", presenter.formatRow(tangkapan));

        TangkapanSummary summary = new TangkapanSummary(7, 4850L, 692.85, tangkapan, 4L, 2L, 1L);
        assertEquals("Total berat: 4.85 kg dari 7 tangkapan", presenter.formatSummary(summary));

        assertEquals("-", presenter.formatTimestamp(null));
        assertTrue(presenter.formatTimestamp(tangkapan.createdAt()).contains("2026"));
        assertFalse(presenter.randomFishingTip().isBlank());
    }
}
