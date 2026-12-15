package ch.parkshare.auth;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ch.parkshare.TestcontainersConfiguration;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@Transactional
class AuthIT {

    @Autowired
    MockMvc mockMvc;

    @Test
    void registrierenLoginUndMe() throws Exception {
        mockMvc.perform(post("/api/auth/registrieren").contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "Anna@Test.ch", "passwort": "geheim123", "vorname": "Anna", "nachname": "Muster"}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.benutzer.email").value("anna@test.ch"))
                .andExpect(jsonPath("$.benutzer.passwortHash").doesNotExist());

        String token = login("anna@test.ch", "geheim123");

        mockMvc.perform(get("/api/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vorname").value("Anna"));
    }

    @Test
    void doppelteEmailLiefert409() throws Exception {
        String body = """
                {"email": "ben@test.ch", "passwort": "geheim123", "vorname": "Ben", "nachname": "Beispiel"}
                """;
        mockMvc.perform(post("/api/auth/registrieren").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/auth/registrieren").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Diese E-Mail ist bereits registriert."));
    }

    @Test
    void ungueltigeRegistrierungLiefert400() throws Exception {
        mockMvc.perform(post("/api/auth/registrieren").contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "keine-mail", "passwort": "kurz", "vorname": "", "nachname": "X"}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fehler.email").exists())
                .andExpect(jsonPath("$.fehler.passwort").exists())
                .andExpect(jsonPath("$.fehler.vorname").exists());
    }

    @Test
    void passwortUeber72BytesLiefert400() throws Exception {
        String passwort = "ä".repeat(37);
        mockMvc.perform(post("/api/auth/registrieren").contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "carla@test.ch", "passwort": "%s", "vorname": "Carla", "nachname": "Meier"}
                        """.formatted(passwort)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fehler.passwort").exists());
    }

    @Test
    void loginMitPasswortUeber72BytesLiefert401() throws Exception {
        registriereBenutzer("dora@test.ch");

        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"dora@test.ch\", \"passwort\": \"%s\"}".formatted("ä".repeat(37))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void falschesPasswortLiefert401() throws Exception {
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"niemand@test.ch\", \"passwort\": \"falsch\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("E-Mail oder Passwort ist falsch."));
    }

    @Test
    void ohneTokenLiefert401AlsProblemDetail() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, containsString("application/problem+json")))
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void ungueltigesTokenLiefert401() throws Exception {
        mockMvc.perform(get("/api/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer kaputt"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Das Token ist ungültig oder abgelaufen."));
    }

    @Test
    void corsErlaubtDasFrontend() throws Exception {
        mockMvc.perform(options("/api/auth/login")
                        .header(HttpHeaders.ORIGIN, "http://localhost:3000")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:3000"));
    }

    @Test
    void swaggerIstOhneLoginErreichbar() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
                .andExpect(jsonPath("$.paths['/api/auth/me'].get.parameters").doesNotExist())
                .andExpect(jsonPath("$.paths['/api/auth/me'].get.security").doesNotExist())
                .andExpect(jsonPath("$.paths['/api/auth/login'].post.security").isEmpty())
                .andExpect(jsonPath("$.paths['/api/auth/registrieren'].post.security").isEmpty())
                .andExpect(jsonPath("$.paths['/api/parkplaetze'].get.security").isEmpty())
                .andExpect(jsonPath("$.paths['/api/parkplaetze'].post.security").doesNotExist())
                .andExpect(jsonPath("$.paths['/api/parkplaetze/{id}'].get.security").isEmpty())
                .andExpect(jsonPath("$.paths['/api/parkplaetze/{id}/belegung'].get.security").isEmpty());
    }

    private void registriereBenutzer(String email) throws Exception {
        mockMvc.perform(post("/api/auth/registrieren").contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "%s", "passwort": "geheim123", "vorname": "Test", "nachname": "Person"}
                        """.formatted(email)))
                .andExpect(status().isCreated());
    }

    private String login(String email, String passwort) throws Exception {
        String antwort = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"%s\", \"passwort\": \"%s\"}".formatted(email, passwort)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(antwort, "$.token");
    }
}
