package ch.parkshare.parkplatz;

import static org.assertj.core.api.Assertions.assertThat;

import ch.parkshare.TestcontainersConfiguration;
import ch.parkshare.benutzer.Benutzer;
import java.math.BigDecimal;
import java.util.List;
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
class ParkplatzRepositoryIT {

    @Autowired
    TestEntityManager em;

    @Autowired
    ParkplatzRepository repository;

    Benutzer anna;

    @BeforeEach
    void setUp() {
        anna = em.persist(new Benutzer("anna@test.ch", "hash", "Anna", "Muster"));
        em.persist(parkplatz("Bahnhofstrasse", "8001", "Zürich"));
        em.persist(parkplatz("Bahnhofstrasse", "3011", "Bern"));
        Parkplatz inaktiv = parkplatz("Seestrasse", "8002", "Zürich");
        inaktiv.deaktivieren();
        em.persist(inaktiv);
        em.flush();
    }

    @Test
    void sucheOhneFilterLiefertNurAktive() {
        assertThat(repository.sucheAktive(null, null)).hasSize(2).allMatch(Parkplatz::isAktiv);
    }

    @Test
    void sucheNachOrtIgnoriertGrossKleinschreibungUndTeilwoerter() {
        List<Parkplatz> treffer = repository.sucheAktive("züri", null);

        assertThat(treffer).extracting(Parkplatz::getOrt).containsExactly("Zürich");
    }

    @Test
    void sucheNachPlz() {
        assertThat(repository.sucheAktive(null, "3011")).extracting(Parkplatz::getOrt).containsExactly("Bern");
        assertThat(repository.sucheAktive("Zürich", "3011")).isEmpty();
    }

    @Test
    void erstelltAmWirdVonDerDatenbankGesetzt() {
        Parkplatz gespeichert = repository.save(parkplatz("Langstrasse", "8004", "Zürich"));
        em.flush();

        assertThat(gespeichert.getErstelltAm()).isNotNull();
    }

    private Parkplatz parkplatz(String strasse, String plz, String ort) {
        return new Parkplatz(anna, strasse, "1", plz, ort, null, new BigDecimal("3.00"), null);
    }
}
