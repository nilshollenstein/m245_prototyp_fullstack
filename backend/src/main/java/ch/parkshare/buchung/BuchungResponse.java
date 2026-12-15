package ch.parkshare.buchung;

import ch.parkshare.benutzer.Benutzer;
import ch.parkshare.parkplatz.Parkplatz;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BuchungResponse(
        Long id,
        ParkplatzKurz parkplatz,
        MieterKurz mieter,
        LocalDateTime startZeit,
        LocalDateTime endZeit,
        BigDecimal gesamtpreis,
        LocalDateTime erstelltAm) {

    public record ParkplatzKurz(Long id, String strasse, String hausnummer, String plz, String ort,
                                String platznummer) {
    }

    public record MieterKurz(Long id, String vorname, String nachname) {
    }

    public static BuchungResponse von(Buchung b) {
        Parkplatz p = b.getParkplatz();
        Benutzer m = b.getMieter();
        return new BuchungResponse(b.getId(),
                new ParkplatzKurz(p.getId(), p.getStrasse(), p.getHausnummer(), p.getPlz(), p.getOrt(),
                        p.getPlatznummer()),
                new MieterKurz(m.getId(), m.getVorname(), m.getNachname()),
                b.getStartZeit(), b.getEndZeit(), b.getGesamtpreis(), b.getErstelltAm());
    }
}
