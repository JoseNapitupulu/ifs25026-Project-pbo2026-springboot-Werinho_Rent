package org.delcom.werinho_rent.adapter.presenter;

import org.delcom.werinho_rent.domain.entity.Tangkapan;
import org.delcom.werinho_rent.usecase.TangkapanSummary;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Presenter untuk memformat berat (gram -> kg), baris tangkapan, dan ringkasan statistik.
 */
public class TangkapanPresenter {

    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", Locale.forLanguageTag("id-ID"));

    public String formatWeight(long beratGram) {
        return String.format(Locale.US, "%,d g (%.2f kg)", beratGram, beratGram / 1000.0);
    }

    public String formatKg(long beratGram) {
        return String.format(Locale.US, "%.2f kg", beratGram / 1000.0);
    }

    public String formatKg(double beratGram) {
        return String.format(Locale.US, "%.2f kg", beratGram / 1000.0);
    }

    public String formatRow(Tangkapan tangkapan) {
        return String.format("[%d] %s | %s | [%s] | %s",
                tangkapan.id(),
                tangkapan.jenisIkan(),
                formatWeight(tangkapan.beratGram()),
                tangkapan.metode().label(),
                tangkapan.lokasi());
    }

    public String formatSummary(TangkapanSummary summary) {
        return String.format("Total berat: %s dari %d tangkapan",
                formatKg(summary.totalBeratGram()),
                summary.totalCount());
    }

    public String formatTimestamp(LocalDateTime timestamp) {
        if (timestamp == null) {
            return "-";
        }
        return timestamp.format(DATE_TIME_FORMAT);
    }
}
