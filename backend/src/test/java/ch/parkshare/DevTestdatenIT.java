package ch.parkshare;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/** Prüft, dass die Testdaten im Profil "dev" fehlerfrei geladen werden. */
@SpringBootTest
@ActiveProfiles("dev")
@Import(TestcontainersConfiguration.class)
class DevTestdatenIT {

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    void testdatenSindGeladen() {
        assertThat(anzahl("benutzer")).isEqualTo(2);
        assertThat(anzahl("parkplatz")).isEqualTo(5);
        assertThat(anzahl("buchung")).isEqualTo(2);
    }

    @Test
    void testbuchungenLiegenInDerZukunft() {
        Integer vergangene = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM buchung WHERE start_zeit <= LOCALTIMESTAMP", Integer.class);
        assertThat(vergangene).isZero();
    }

    private int anzahl(String tabelle) {
        return jdbcTemplate.queryForObject("SELECT count(*) FROM " + tabelle, Integer.class);
    }
}
