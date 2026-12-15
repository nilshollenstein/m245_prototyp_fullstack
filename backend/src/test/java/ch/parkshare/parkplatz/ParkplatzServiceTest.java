package ch.parkshare.parkplatz;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import ch.parkshare.benutzer.Benutzer;
import ch.parkshare.benutzer.BenutzerRepository;
import ch.parkshare.common.ForbiddenException;
import ch.parkshare.common.NotFoundException;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class ParkplatzServiceTest {

    static final Long ANNA_ID = 1L;
    static final Long BEN_ID = 2L;

    @Mock
    ParkplatzRepository parkplatzRepository;

    @Mock
    BenutzerRepository benutzerRepository;

    @InjectMocks
    ParkplatzService service;

    Parkplatz parkplatz;

    @BeforeEach
    void setUp() {
        Benutzer anna = new Benutzer("anna@test.ch", "hash", "Anna", "Muster");
        ReflectionTestUtils.setField(anna, "id", ANNA_ID);
        parkplatz = new Parkplatz(anna, "Bahnhofstrasse", "5", "8001", "Zürich", null, new BigDecimal("3.00"), null);
        ReflectionTestUtils.setField(parkplatz, "id", 10L);
    }

    @Test
    void besitzerKannBearbeiten() {
        when(parkplatzRepository.findByIdMitSperre(10L)).thenReturn(Optional.of(parkplatz));

        ParkplatzResponse antwort = service.bearbeiten(ANNA_ID, 10L, new ParkplatzRequest("Seestrasse", " ", "8002",
                "Zürich", "", new BigDecimal("4.5"), null));

        assertThat(antwort.strasse()).isEqualTo("Seestrasse");
        assertThat(antwort.hausnummer()).isNull();
        assertThat(antwort.preisProStunde()).isEqualTo(new BigDecimal("4.50"));
    }

    @Test
    void fremderBenutzerDarfNichtBearbeiten() {
        when(parkplatzRepository.findByIdMitSperre(10L)).thenReturn(Optional.of(parkplatz));

        assertThatThrownBy(() -> service.bearbeiten(BEN_ID, 10L, new ParkplatzRequest("Seestrasse", null, "8002",
                "Zürich", null, BigDecimal.ONE, null)))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void entfernenDeaktiviertNur() {
        when(parkplatzRepository.findByIdMitSperre(10L)).thenReturn(Optional.of(parkplatz));

        service.entfernen(ANNA_ID, 10L);

        assertThat(parkplatz.isAktiv()).isFalse();
    }

    @Test
    void fremderBenutzerDarfNichtEntfernen() {
        when(parkplatzRepository.findByIdMitSperre(10L)).thenReturn(Optional.of(parkplatz));

        assertThatThrownBy(() -> service.entfernen(BEN_ID, 10L)).isInstanceOf(ForbiddenException.class);
        assertThat(parkplatz.isAktiv()).isTrue();
    }

    @Test
    void entfernterParkplatzKannNichtMehrBearbeitetWerden() {
        parkplatz.deaktivieren();
        when(parkplatzRepository.findByIdMitSperre(10L)).thenReturn(Optional.of(parkplatz));

        assertThatThrownBy(() -> service.bearbeiten(ANNA_ID, 10L, new ParkplatzRequest("Seestrasse", null, "8002",
                "Zürich", null, BigDecimal.ONE, null)))
                .isInstanceOf(NotFoundException.class);
        assertThat(parkplatz.isAktiv()).isFalse();
    }

    @Test
    void inaktiverParkplatzIstNichtAuffindbar() {
        when(parkplatzRepository.findByIdAndAktivTrue(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findeAktiven(10L)).isInstanceOf(NotFoundException.class);
    }
}
