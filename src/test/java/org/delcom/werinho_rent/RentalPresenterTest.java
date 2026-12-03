package org.delcom.werinho_rent;

import org.delcom.werinho_rent.adapter.presenter.RentalPresenter;
import org.delcom.werinho_rent.domain.entity.Rental;
import org.delcom.werinho_rent.domain.entity.RentalStatus;
import org.delcom.werinho_rent.domain.entity.VehicleType;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RentalPresenterTest {

    private final RentalPresenter presenter = new RentalPresenter();

    @Test
    void formatCurrencyUsesThousandsAndTwoDecimals() {
        assertEquals("Rp 1,000,000.00", presenter.formatCurrency(1_000_000L));
    }

    @Test
    void formatDuration() {
        assertEquals("3 hari", presenter.formatDuration(3));
    }

    @Test
    void rentalRowContainsIdTotalAndStatus() {
        Rental rental = new Rental(7, 1, "budi", 2, "Avanza", VehicleType.CAR,
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 3), 3, 900_000L,
                RentalStatus.ACTIVE, null, Instant.now());
        assertEquals("[7] Avanza | Rp 900,000.00 | [Aktif]", presenter.rentalRow(rental));
    }

    @Test
    void formatPeriod() {
        assertEquals("01 Jan 2026 - 03 Jan 2026",
                presenter.formatPeriod(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 3)));
    }
}
