package org.delcom.werinho_rent.adapter.presenter;

import org.delcom.werinho_rent.domain.entity.Rental;
import org.delcom.werinho_rent.domain.entity.Vehicle;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Format uang/tanggal/teks untuk tampilan. Bukan tanggung jawab entity.
 */
public class RentalPresenter {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy", new Locale("id", "ID"));

    public String formatCurrency(long amount) {
        return "Rp " + String.format(Locale.US, "%,.2f", (double) amount);
    }

    public String formatDuration(int days) {
        return days + " hari";
    }

    public String formatDate(LocalDate date) {
        return date == null ? "-" : date.format(DATE_FORMAT);
    }

    public String formatPeriod(LocalDate start, LocalDate end) {
        return formatDate(start) + " - " + formatDate(end);
    }

    public String vehicleLabel(Vehicle vehicle) {
        String brand = vehicle.brand() == null ? "" : " " + vehicle.brand();
        return vehicle.name() + brand + " (" + vehicle.type().label() + ")";
    }

    public String rentalRow(Rental rental) {
        return "[" + rental.id() + "] " + rental.vehicleName()
                + " | " + formatCurrency(rental.totalPrice())
                + " | [" + rental.status().label() + "]";
    }

    public String summarizeLine(String label, long amount) {
        return label + ": " + formatCurrency(amount);
    }
}
