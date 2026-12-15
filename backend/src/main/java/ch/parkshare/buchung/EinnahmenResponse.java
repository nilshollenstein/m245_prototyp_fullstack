package ch.parkshare.buchung;

import java.math.BigDecimal;

public record EinnahmenResponse(Long parkplatzId, long anzahlBuchungen, BigDecimal total) {
}
