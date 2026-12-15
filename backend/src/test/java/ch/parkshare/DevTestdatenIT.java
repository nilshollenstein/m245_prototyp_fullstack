package ch.parkshare;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles({"dev", "test"})
@Import(TestcontainersConfiguration.class)
class DevTestdatenIT {

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Autowired
    PasswordEncoder passwordEncoder;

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

    @Test
    void testbenutzerKoennenSichMitTest1234Anmelden() {
        String hash = jdbcTemplate.queryForObject(
                "SELECT passwort_hash FROM benutzer WHERE email = 'anna@example.com'", String.class);
        assertThat(passwordEncoder.matches("test1234", hash)).isTrue();
    }

    private int anzahl(String tabelle) {
        return jdbcTemplate.queryForObject("SELECT count(*) FROM " + tabelle, Integer.class);
    }
}
