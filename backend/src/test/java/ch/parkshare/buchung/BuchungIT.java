package ch.parkshare.buchung;

import static ch.parkshare.ApiTestHelfer.erfasseParkplatz;
import static ch.parkshare.ApiTestHelfer.mitToken;
import static ch.parkshare.ApiTestHelfer.registriereNeuenBenutzer;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ch.parkshare.TestcontainersConfiguration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@Transactional
class BuchungIT {

    static final LocalDateTime MORGEN = LocalDateTime.now().plusDays(1).truncatedTo(ChronoUnit.DAYS);

    @Autowired
    MockMvc mockMvc;

    String besitzer;
    String mieter;
    Long parkplatzId;

    @BeforeEach
    void setUp() throws Exception {
        besitzer = registriereNeuenBenutzer(mockMvc);
        mieter = registriereNeuenBenutzer(mockMvc);
        parkplatzId = erfasseParkplatz(mockMvc, besitzer, "3.50");
    }

    @Test
    void buchenBerechnetPreisUndIgnoriertClientPreis() throws Exception {
        buche(mieter, MORGEN.plusHours(8), MORGEN.plusHours(9).plusMinutes(30), ", \"gesamtpreis\": 0.01")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.gesamtpreis").value(5.25))
                .andExpect(jsonPath("$.parkplatz.id").value(parkplatzId))
                .andExpect(jsonPath("$.startZeit").value(MORGEN.plusHours(8).toString() + ":00"));
    }

    @Test
    void ueberschneidungLiefert409() throws Exception {
        buche(mieter, MORGEN.plusHours(8), MORGEN.plusHours(10), "").andExpect(status().isCreated());

        buche(registriereNeuenBenutzer(mockMvc), MORGEN.plusHours(9), MORGEN.plusHours(11), "")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Der Parkplatz ist in diesem Zeitraum bereits gebucht."));
        buche(mieter, MORGEN.plusHours(10), MORGEN.plusHours(11), "").andExpect(status().isCreated());
    }

    @Test
    void eigenenParkplatzBuchenLiefert409() throws Exception {
        buche(besitzer, MORGEN.plusHours(8), MORGEN.plusHours(9), "").andExpect(status().isConflict());
    }

    @Test
    void inaktiverParkplatzLiefert404() throws Exception {
        mockMvc.perform(mitToken(delete("/api/parkplaetze/{id}", parkplatzId), besitzer))
                .andExpect(status().isNoContent());

        buche(mieter, MORGEN.plusHours(8), MORGEN.plusHours(9), "").andExpect(status().isNotFound());
    }

    @Test
    void ungueltigerZeitraumLiefert400() throws Exception {
        buche(mieter, LocalDateTime.now().minusHours(1), MORGEN, "").andExpect(status().isBadRequest());
        buche(mieter, MORGEN.plusHours(9), MORGEN.plusHours(8), "").andExpect(status().isBadRequest());
        mockMvc.perform(mitToken(post("/api/buchungen"), mieter).contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fehler.parkplatzId").exists());
    }

    @Test
    void buchenBrauchtLogin() throws Exception {
        mockMvc.perform(post("/api/buchungen").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void einnahmenUndBuchungenSiehtNurDerBesitzer() throws Exception {
        buche(mieter, MORGEN.plusHours(8), MORGEN.plusHours(12), "").andExpect(status().isCreated());
        buche(mieter, MORGEN.plusHours(14), MORGEN.plusHours(15).plusMinutes(30), "")
                .andExpect(status().isCreated());

        mockMvc.perform(mitToken(get("/api/parkplaetze/{id}/einnahmen", parkplatzId), besitzer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.anzahlBuchungen").value(2))
                .andExpect(jsonPath("$.total").value(19.25));
        mockMvc.perform(mitToken(get("/api/parkplaetze/{id}/buchungen", parkplatzId), besitzer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].mieter.vorname").value("Test"));

        mockMvc.perform(mitToken(get("/api/parkplaetze/{id}/einnahmen", parkplatzId), mieter))
                .andExpect(status().isForbidden());
        mockMvc.perform(mitToken(get("/api/parkplaetze/{id}/buchungen", parkplatzId), mieter))
                .andExpect(status().isForbidden());
    }

    @Test
    void einnahmenBleibenNachDemEntfernenErhalten() throws Exception {
        buche(mieter, MORGEN.plusHours(8), MORGEN.plusHours(10), "").andExpect(status().isCreated());
        mockMvc.perform(mitToken(delete("/api/parkplaetze/{id}", parkplatzId), besitzer))
                .andExpect(status().isNoContent());

        mockMvc.perform(mitToken(get("/api/parkplaetze/{id}/einnahmen", parkplatzId), besitzer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(7.0));
        mockMvc.perform(mitToken(get("/api/buchungen/meine"), mieter))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void belegungIstOhneLoginSichtbarUndOhneMieterdaten() throws Exception {
        buche(mieter, MORGEN.plusHours(8), MORGEN.plusHours(10), "").andExpect(status().isCreated());

        mockMvc.perform(get("/api/parkplaetze/{id}/belegung", parkplatzId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].startZeit").exists())
                .andExpect(jsonPath("$[0].mieter").doesNotExist());
    }

    private ResultActions buche(String token, LocalDateTime start, LocalDateTime ende, String extra)
            throws Exception {
        return mockMvc.perform(mitToken(post("/api/buchungen"), token).contentType(MediaType.APPLICATION_JSON)
                .content("{\"parkplatzId\": %d, \"startZeit\": \"%s\", \"endZeit\": \"%s\"%s}"
                        .formatted(parkplatzId, start, ende, extra)));
    }
}
