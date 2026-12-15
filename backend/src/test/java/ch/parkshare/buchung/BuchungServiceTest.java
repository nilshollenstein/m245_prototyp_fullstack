package ch.parkshare.buchung;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ch.parkshare.benutzer.Benutzer;
import ch.parkshare.benutzer.BenutzerRepository;
import ch.parkshare.common.BadRequestException;
import ch.parkshare.common.ConflictException;
import ch.parkshare.common.ForbiddenException;
import ch.parkshare.common.NotFoundException;
import ch.parkshare.common.ZeitConfig;
import ch.parkshare.parkplatz.Parkplatz;
import ch.parkshare.parkplatz.ParkplatzRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

class BuchungServiceTest {

    static final LocalDateTime JETZT = LocalDateTime.of(2030, 1, 1, 8, 0);
    static final Long ANNA_ID = 1L;
    static final Long BEN_ID = 2L;

    BuchungRepository buchungRepository = Mockito.mock(BuchungRepository.class);
    ParkplatzRepository parkplatzRepository = Mockito.mock(ParkplatzRepository.class);
    BenutzerRepository benutzerRepository = Mockito.mock(BenutzerRepository.class);
    Clock clock = Clock.fixed(JETZT.atZone(ZeitConfig.ZONE).toInstant(), ZeitConfig.ZONE);
    BuchungService service = new BuchungService(buchungRepository, parkplatzRepository, benutzerRepository, clock);

    Parkplatz parkplatz;
    Benutzer ben;

    @BeforeEach
    void setUp() {
        Benutzer anna = benutzer(ANNA_ID, "Anna");
        ben = benutzer(BEN_ID, "Ben");
        parkplatz = new Parkplatz(anna, "Bahnhofstrasse", "5", "8001", "Zürich", null, new BigDecimal("3.50"), null);
        ReflectionTestUtils.setField(parkplatz, "id", 10L);
        when(parkplatzRepository.findByIdMitSperre(10L)).thenReturn(Optional.of(parkplatz));
        when(benutzerRepository.getReferenceById(BEN_ID)).thenReturn(ben);
        when(buchungRepository.saveAndFlush(any())).thenAnswer(i -> i.getArgument(0));
    }

    @ParameterizedTest
    @CsvSource({
            "3.50, 90, 5.25",
            "3.00, 240, 12.00",
            "2.00, 7, 0.23",
            "2.50, 1, 0.04",
            "0.05, 1, 0.00",
            "0.00, 60, 0.00"
    })
    void preisIstMinutengenauUndAufZweiStellenGerundet(String preisProStunde, long minuten, String erwartet) {
        BigDecimal preis = BuchungService.berechnePreis(new BigDecimal(preisProStunde), JETZT,
                JETZT.plusMinutes(minuten));

        assertThat(preis).isEqualTo(new BigDecimal(erwartet));
    }

    @Test
    void buchenBerechnetDenPreisImBackend() {
        BuchungResponse antwort = service.buchen(BEN_ID,
                new BuchungRequest(10L, JETZT.plusHours(1), JETZT.plusHours(2).plusMinutes(30)));

        assertThat(antwort.gesamtpreis()).isEqualTo(new BigDecimal("5.25"));
        assertThat(antwort.mieter().id()).isEqualTo(BEN_ID);
    }

    @Test
    void sekundenWerdenAbgeschnitten() {
        service.buchen(BEN_ID, new BuchungRequest(10L, JETZT.plusHours(1).plusSeconds(59),
                JETZT.plusHours(2).plusSeconds(30)));

        ArgumentCaptor<Buchung> gespeichert = ArgumentCaptor.forClass(Buchung.class);
        verify(buchungRepository).saveAndFlush(gespeichert.capture());
        assertThat(gespeichert.getValue().getStartZeit()).isEqualTo(JETZT.plusHours(1));
        assertThat(gespeichert.getValue().getEndZeit()).isEqualTo(JETZT.plusHours(2));
    }

    @Test
    void startInDerVergangenheitIstUngueltig() {
        assertThatThrownBy(() -> service.buchen(BEN_ID, new BuchungRequest(10L, JETZT, JETZT.plusHours(1))))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Zukunft");
    }

    @Test
    void startMussVorDemEndeLiegen() {
        assertThatThrownBy(() -> service.buchen(BEN_ID,
                new BuchungRequest(10L, JETZT.plusHours(2), JETZT.plusHours(2))))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("vor der Endzeit");
    }

    @Test
    void inaktiverParkplatzIstNichtBuchbar() {
        parkplatz.deaktivieren();

        assertThatThrownBy(() -> service.buchen(BEN_ID, new BuchungRequest(10L, JETZT.plusHours(1),
                JETZT.plusHours(2))))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void eigenerParkplatzIstNichtBuchbar() {
        assertThatThrownBy(() -> service.buchen(ANNA_ID, new BuchungRequest(10L, JETZT.plusHours(1),
                JETZT.plusHours(2))))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void ueberschneidungIstNichtBuchbar() {
        when(buchungRepository.existiertUeberschneidung(10L, JETZT.plusHours(1), JETZT.plusHours(2)))
                .thenReturn(true);

        assertThatThrownBy(() -> service.buchen(BEN_ID, new BuchungRequest(10L, JETZT.plusHours(1),
                JETZT.plusHours(2))))
                .isInstanceOf(ConflictException.class);
        verify(buchungRepository, never()).saveAndFlush(any());
    }

    @Test
    void zuHoherGesamtpreisWirdAbgelehnt() {
        ReflectionTestUtils.setField(parkplatz, "preisProStunde", new BigDecimal("50000000.00"));

        assertThatThrownBy(() -> service.buchen(BEN_ID, new BuchungRequest(10L, JETZT.plusHours(1),
                JETZT.plusHours(3))))
                .isInstanceOf(BadRequestException.class);
        verify(buchungRepository, never()).saveAndFlush(any());
    }

    @Test
    void einnahmenSiehtNurDerBesitzer() {
        when(parkplatzRepository.findById(10L)).thenReturn(Optional.of(parkplatz));
        when(buchungRepository.summiereEinnahmen(10L)).thenReturn(new EinnahmenSumme(2, new BigDecimal("17.25")));

        assertThat(service.einnahmen(ANNA_ID, 10L).total()).isEqualTo(new BigDecimal("17.25"));
        assertThatThrownBy(() -> service.einnahmen(BEN_ID, 10L)).isInstanceOf(ForbiddenException.class);
    }

    private static Benutzer benutzer(Long id, String vorname) {
        Benutzer benutzer = new Benutzer(vorname.toLowerCase() + "@test.ch", "hash", vorname, "Test");
        ReflectionTestUtils.setField(benutzer, "id", id);
        return benutzer;
    }
}
