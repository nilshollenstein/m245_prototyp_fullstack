package ch.parkshare;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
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
        Integer testdatenMigrationen = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM flyway_schema_history WHERE version = '1.1'", Integer.class);
        assertThat(testdatenMigrationen).isZero();
    }
}
