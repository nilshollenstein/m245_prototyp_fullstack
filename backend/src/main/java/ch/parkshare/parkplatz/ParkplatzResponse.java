package ch.parkshare.parkplatz;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ParkplatzResponse(
        Long id,
        Long besitzerId,
        String strasse,
        String hausnummer,
        String plz,
        String ort,
        String platznummer,
        BigDecimal preisProStunde,
        String beschreibung,
        boolean aktiv,
        LocalDateTime erstelltAm) {

    public static ParkplatzResponse von(Parkplatz p) {
        return new ParkplatzResponse(p.getId(), p.getBesitzer().getId(), p.getStrasse(), p.getHausnummer(),
                p.getPlz(), p.getOrt(), p.getPlatznummer(), p.getPreisProStunde(), p.getBeschreibung(),
                p.isAktiv(), p.getErstelltAm());
    }
}
