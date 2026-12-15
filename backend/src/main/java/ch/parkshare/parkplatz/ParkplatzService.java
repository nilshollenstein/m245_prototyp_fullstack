package ch.parkshare.parkplatz;

import ch.parkshare.benutzer.BenutzerRepository;
import ch.parkshare.common.ForbiddenException;
import ch.parkshare.common.NotFoundException;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ParkplatzService {

    private final ParkplatzRepository parkplatzRepository;
    private final BenutzerRepository benutzerRepository;

    public ParkplatzService(ParkplatzRepository parkplatzRepository, BenutzerRepository benutzerRepository) {
        this.parkplatzRepository = parkplatzRepository;
        this.benutzerRepository = benutzerRepository;
    }

    @Transactional(readOnly = true)
    public List<ParkplatzResponse> suche(String ort, String plz) {
        return parkplatzRepository.sucheAktive(leerZuNull(ort), leerZuNull(plz)).stream()
                .map(ParkplatzResponse::von)
                .toList();
    }

    @Transactional(readOnly = true)
    public ParkplatzResponse findeAktiven(Long id) {
        return ParkplatzResponse.von(ladeAktiven(id));
    }

    @Transactional(readOnly = true)
    public List<ParkplatzResponse> meine(Long benutzerId) {
        return parkplatzRepository.findByBesitzerIdOrderByErstelltAmDescIdDesc(benutzerId).stream()
                .map(ParkplatzResponse::von)
                .toList();
    }

    @Transactional
    public ParkplatzResponse erfassen(Long benutzerId, ParkplatzRequest r) {
        Parkplatz parkplatz = new Parkplatz(benutzerRepository.getReferenceById(benutzerId), r.strasse().trim(),
                leerZuNull(r.hausnummer()), r.plz(), r.ort().trim(), leerZuNull(r.platznummer()),
                r.preisProStunde().setScale(2, RoundingMode.HALF_UP), leerZuNull(r.beschreibung()));
        return ParkplatzResponse.von(parkplatzRepository.saveAndFlush(parkplatz));
    }

    @Transactional
    public ParkplatzResponse bearbeiten(Long benutzerId, Long id, ParkplatzRequest r) {
        Parkplatz parkplatz = ladeEigenenAktiven(benutzerId, id);
        parkplatz.aktualisieren(r.strasse().trim(), leerZuNull(r.hausnummer()), r.plz(), r.ort().trim(),
                leerZuNull(r.platznummer()), r.preisProStunde().setScale(2, RoundingMode.HALF_UP),
                leerZuNull(r.beschreibung()));
        return ParkplatzResponse.von(parkplatz);
    }

    @Transactional
    public void entfernen(Long benutzerId, Long id) {
        ladeEigenenAktiven(benutzerId, id).deaktivieren();
    }

    private Parkplatz ladeAktiven(Long id) {
        return parkplatzRepository.findByIdAndAktivTrue(id)
                .orElseThrow(() -> new NotFoundException("Parkplatz nicht gefunden."));
    }

    private Parkplatz ladeEigenenAktiven(Long benutzerId, Long id) {
        Parkplatz parkplatz = parkplatzRepository.findByIdMitSperre(id)
                .filter(Parkplatz::isAktiv)
                .orElseThrow(() -> new NotFoundException("Parkplatz nicht gefunden."));
        if (!parkplatz.gehoertZu(benutzerId)) {
            throw new ForbiddenException("Nur der Besitzer darf diesen Parkplatz ändern.");
        }
        return parkplatz;
    }

    private static String leerZuNull(String wert) {
        return wert == null || wert.isBlank() ? null : wert.trim();
    }
}
