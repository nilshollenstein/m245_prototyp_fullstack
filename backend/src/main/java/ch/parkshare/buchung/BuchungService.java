package ch.parkshare.buchung;

import ch.parkshare.benutzer.BenutzerRepository;
import ch.parkshare.common.BadRequestException;
import ch.parkshare.common.ConflictException;
import ch.parkshare.common.ForbiddenException;
import ch.parkshare.common.NotFoundException;
import ch.parkshare.parkplatz.Parkplatz;
import ch.parkshare.parkplatz.ParkplatzRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BuchungService {

    private static final BigDecimal MINUTEN_PRO_STUNDE = BigDecimal.valueOf(60);
    private static final BigDecimal MAX_GESAMTPREIS = new BigDecimal("99999999.99");

    private final BuchungRepository buchungRepository;
    private final ParkplatzRepository parkplatzRepository;
    private final BenutzerRepository benutzerRepository;
    private final Clock clock;

    public BuchungService(BuchungRepository buchungRepository, ParkplatzRepository parkplatzRepository,
                          BenutzerRepository benutzerRepository, Clock clock) {
        this.buchungRepository = buchungRepository;
        this.parkplatzRepository = parkplatzRepository;
        this.benutzerRepository = benutzerRepository;
        this.clock = clock;
    }

    @Transactional
    public BuchungResponse buchen(Long mieterId, BuchungRequest request) {
        LocalDateTime start = request.startZeit().truncatedTo(ChronoUnit.MINUTES);
        LocalDateTime ende = request.endZeit().truncatedTo(ChronoUnit.MINUTES);
        if (!start.isAfter(LocalDateTime.now(clock))) {
            throw new BadRequestException("Die Startzeit muss in der Zukunft liegen.");
        }
        if (!start.isBefore(ende)) {
            throw new BadRequestException("Die Startzeit muss vor der Endzeit liegen.");
        }

        Parkplatz parkplatz = parkplatzRepository.findByIdMitSperre(request.parkplatzId())
                .filter(Parkplatz::isAktiv)
                .orElseThrow(() -> new NotFoundException("Parkplatz nicht gefunden."));
        if (parkplatz.gehoertZu(mieterId)) {
            throw new ConflictException("Den eigenen Parkplatz kann man nicht buchen.");
        }
        if (buchungRepository.existiertUeberschneidung(parkplatz.getId(), start, ende)) {
            throw new ConflictException("Der Parkplatz ist in diesem Zeitraum bereits gebucht.");
        }

        BigDecimal gesamtpreis = berechnePreis(parkplatz.getPreisProStunde(), start, ende);
        if (gesamtpreis.compareTo(MAX_GESAMTPREIS) > 0) {
            throw new BadRequestException("Der Gesamtpreis ist zu hoch, bitte einen kürzeren Zeitraum wählen.");
        }
        Buchung buchung = new Buchung(parkplatz, benutzerRepository.getReferenceById(mieterId), start, ende,
                gesamtpreis);
        return BuchungResponse.von(buchungRepository.saveAndFlush(buchung));
    }

    @Transactional(readOnly = true)
    public List<BuchungResponse> meine(Long mieterId) {
        return buchungRepository.findByMieterIdOrderByStartZeitDesc(mieterId).stream()
                .map(BuchungResponse::von)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BuchungResponse> buchungenVonParkplatz(Long besitzerId, Long parkplatzId) {
        ladeEigenen(besitzerId, parkplatzId);
        return buchungRepository.findByParkplatzIdOrderByStartZeitAsc(parkplatzId).stream()
                .map(BuchungResponse::von)
                .toList();
    }

    @Transactional(readOnly = true)
    public EinnahmenResponse einnahmen(Long besitzerId, Long parkplatzId) {
        ladeEigenen(besitzerId, parkplatzId);
        EinnahmenSumme summe = buchungRepository.summiereEinnahmen(parkplatzId);
        return new EinnahmenResponse(parkplatzId, summe.anzahlBuchungen(), summe.total());
    }

    @Transactional(readOnly = true)
    public List<BelegungResponse> belegung(Long parkplatzId) {
        if (parkplatzRepository.findByIdAndAktivTrue(parkplatzId).isEmpty()) {
            throw new NotFoundException("Parkplatz nicht gefunden.");
        }
        return buchungRepository.findByParkplatzIdAndEndZeitAfterOrderByStartZeitAsc(parkplatzId,
                        LocalDateTime.now(clock)).stream()
                .map(b -> new BelegungResponse(b.getStartZeit(), b.getEndZeit()))
                .toList();
    }

    static BigDecimal berechnePreis(BigDecimal preisProStunde, LocalDateTime start, LocalDateTime ende) {
        long minuten = Duration.between(start, ende).toMinutes();
        return preisProStunde.multiply(BigDecimal.valueOf(minuten))
                .divide(MINUTEN_PRO_STUNDE, 2, RoundingMode.HALF_UP);
    }

    private void ladeEigenen(Long besitzerId, Long parkplatzId) {
        Parkplatz parkplatz = parkplatzRepository.findById(parkplatzId)
                .orElseThrow(() -> new NotFoundException("Parkplatz nicht gefunden."));
        if (!parkplatz.gehoertZu(besitzerId)) {
            throw new ForbiddenException("Nur der Besitzer sieht diese Angaben.");
        }
    }
}
