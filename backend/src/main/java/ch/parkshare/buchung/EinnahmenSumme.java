package ch.parkshare.buchung;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record EinnahmenSumme(long anzahlBuchungen, BigDecimal total) {

    public EinnahmenSumme {
        total = (total == null ? BigDecimal.ZERO : total).setScale(2, RoundingMode.HALF_UP);
    }
}
