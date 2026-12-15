package ch.parkshare;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

/** Prüft, dass die Anwendung startet, Flyway das Schema anlegt und Hibernate es validiert. */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class ParkshareApplicationIT {

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    void kontextStartetUndSchemaIstAngelegt() {
        Integer anzahlTabellen = jdbcTemplate.queryForObject("""
                SELECT count(*) FROM information_schema.tables
                WHERE table_schema = 'public' AND table_name IN ('benutzer', 'parkplatz', 'buchung')
                """, Integer.class);
        assertThat(anzahlTabellen).isEqualTo(3);
    }

    @Test
    void ohneDevProfilWerdenKeineTestdatenGeladen() {
        Integer anzahlBenutzer = jdbcTemplate.queryForObject("SELECT count(*) FROM benutzer", Integer.class);
        assertThat(anzahlBenutzer).isZero();
    }
}
