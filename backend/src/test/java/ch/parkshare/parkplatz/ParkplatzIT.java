package ch.parkshare.parkplatz;

import static ch.parkshare.ApiTestHelfer.erfasseParkplatz;
import static ch.parkshare.ApiTestHelfer.mitToken;
import static ch.parkshare.ApiTestHelfer.parkplatzJson;
import static ch.parkshare.ApiTestHelfer.registriereNeuenBenutzer;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ch.parkshare.TestcontainersConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@Transactional
class ParkplatzIT {

    @Autowired
    MockMvc mockMvc;

    String besitzer;
    String fremder;
    Long parkplatzId;

    @BeforeEach
    void setUp() throws Exception {
        besitzer = registriereNeuenBenutzer(mockMvc);
        fremder = registriereNeuenBenutzer(mockMvc);
        parkplatzId = erfasseParkplatz(mockMvc, besitzer, "3.50");
    }

    @Test
    void parkplaetzeSindOhneLoginSichtbar() throws Exception {
        mockMvc.perform(get("/api/parkplaetze").param("ort", "zürich").param("plz", "8001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem(parkplatzId.intValue())));
        mockMvc.perform(get("/api/parkplaetze/{id}", parkplatzId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.preisProStunde").value(3.5))
                .andExpect(jsonPath("$.aktiv").value(true));
    }

    @Test
    void erfassenBrauchtLogin() throws Exception {
        mockMvc.perform(post("/api/parkplaetze").contentType(MediaType.APPLICATION_JSON)
                        .content(parkplatzJson("Seestrasse", "8002", "Zürich", "2.00")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void ungueltigeEingabenLiefern400() throws Exception {
        mockMvc.perform(mitToken(post("/api/parkplaetze"), besitzer).contentType(MediaType.APPLICATION_JSON)
                        .content(parkplatzJson("", "80", "Zürich", "-1")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fehler.strasse").exists())
                .andExpect(jsonPath("$.fehler.plz").value("muss aus 4 Ziffern bestehen"))
                .andExpect(jsonPath("$.fehler.preisProStunde").exists());
    }

    @Test
    void besitzerKannBearbeiten() throws Exception {
        mockMvc.perform(mitToken(put("/api/parkplaetze/{id}", parkplatzId), besitzer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(parkplatzJson("Seestrasse", "8002", "Zürich", "4.00")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.strasse").value("Seestrasse"));
    }

    @Test
    void fremderBekommt403() throws Exception {
        mockMvc.perform(mitToken(put("/api/parkplaetze/{id}", parkplatzId), fremder)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(parkplatzJson("Seestrasse", "8002", "Zürich", "4.00")))
                .andExpect(status().isForbidden());
        mockMvc.perform(mitToken(delete("/api/parkplaetze/{id}", parkplatzId), fremder))
                .andExpect(status().isForbidden());
    }

    @Test
    void entfernterParkplatzVerschwindetAusDerSucheBleibtAberInMeine() throws Exception {
        mockMvc.perform(mitToken(delete("/api/parkplaetze/{id}", parkplatzId), besitzer))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/parkplaetze"))
                .andExpect(jsonPath("$[*].id", not(hasItem(parkplatzId.intValue()))));
        mockMvc.perform(get("/api/parkplaetze/{id}", parkplatzId))
                .andExpect(status().isNotFound());
        mockMvc.perform(mitToken(get("/api/parkplaetze/meine"), besitzer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(parkplatzId))
                .andExpect(jsonPath("$[0].aktiv").value(false));
    }

    @Test
    void meineBrauchtLogin() throws Exception {
        mockMvc.perform(get("/api/parkplaetze/meine")).andExpect(status().isUnauthorized());
    }

    @Test
    void unbekannterParkplatzLiefert404() throws Exception {
        mockMvc.perform(get("/api/parkplaetze/{id}", 999999)).andExpect(status().isNotFound());
    }
}
