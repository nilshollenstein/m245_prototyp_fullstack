package ch.parkshare.buchung;

import static org.assertj.core.api.Assertions.assertThat;

import ch.parkshare.TestcontainersConfiguration;
import ch.parkshare.benutzer.Benutzer;
import ch.parkshare.parkplatz.Parkplatz;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class BuchungRepositoryIT {

    static final LocalDateTime START = LocalDateTime.of(2030, 1, 1, 10, 0);

    @Autowired
    TestEntityManager em;

    @Autowired
    BuchungRepository repository;

    Parkplatz parkplatz;
    Benutzer ben;

    @BeforeEach
    void setUp() {
        Benutzer anna = em.persist(new Benutzer("anna@test.ch", "hash", "Anna", "Muster"));
        ben = em.persist(new Benutzer("ben@test.ch", "hash", "Ben", "Beispiel"));
        parkplatz = em.persist(new Parkplatz(anna, "Bahnhofstrasse", "5", "8001", "Zürich", null,
                new BigDecimal("3.00"), null));
        em.persist(new Buchung(parkplatz, ben, START, START.plusHours(2), new BigDecimal("6.00")));
        em.flush();
    }

    @Test
    void erkenntUeberschneidungen() {
        assertThat(ueberschneidet(START.plusHours(1), START.plusHours(3))).isTrue();
        assertThat(ueberschneidet(START.minusHours(1), START.plusMinutes(1))).isTrue();
        assertThat(ueberschneidet(START.plusMinutes(30), START.plusMinutes(60))).isTrue();
    }

    @Test
    void angrenzendeZeitraeumeSindErlaubt() {
        assertThat(ueberschneidet(START.minusHours(1), START)).isFalse();
        assertThat(ueberschneidet(START.plusHours(2), START.plusHours(3))).isFalse();
    }

    @Test
    void summiertEinnahmen() {
        em.persist(new Buchung(parkplatz, ben, START.plusDays(1), START.plusDays(1).plusMinutes(90),
                new BigDecimal("4.50")));
        em.flush();

        EinnahmenSumme summe = repository.summiereEinnahmen(parkplatz.getId());

        assertThat(summe.anzahlBuchungen()).isEqualTo(2);
        assertThat(summe.total()).isEqualByComparingTo("10.50");
    }

    @Test
    void einnahmenOhneBuchungenSindNull() {
        Parkplatz leer = em.persist(new Parkplatz(parkplatz.getBesitzer(), "Seestrasse", "1", "8002", "Zürich", null,
                new BigDecimal("2.00"), null));

        EinnahmenSumme summe = repository.summiereEinnahmen(leer.getId());

        assertThat(summe.anzahlBuchungen()).isZero();
        assertThat(summe.total()).isEqualTo(new BigDecimal("0.00"));
    }

    @Test
    void belegungEnthaeltNurNochNichtBeendeteBuchungen() {
        assertThat(repository.findByParkplatzIdAndEndZeitAfterOrderByStartZeitAsc(
                parkplatz.getId(), START.plusHours(1))).hasSize(1);
        assertThat(repository.findByParkplatzIdAndEndZeitAfterOrderByStartZeitAsc(
                parkplatz.getId(), START.plusHours(2))).isEmpty();
    }

    private boolean ueberschneidet(LocalDateTime start, LocalDateTime ende) {
        return repository.existiertUeberschneidung(parkplatz.getId(), start, ende);
    }
}
