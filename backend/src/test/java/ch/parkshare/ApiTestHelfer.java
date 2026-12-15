package ch.parkshare;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

public final class ApiTestHelfer {

    private ApiTestHelfer() {
    }

    public static String registriereNeuenBenutzer(MockMvc mockMvc) throws Exception {
        String email = UUID.randomUUID() + "@test.ch";
        String antwort = mockMvc.perform(post("/api/auth/registrieren").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "%s", "passwort": "geheim123", "vorname": "Test", "nachname": "Person"}
                                """.formatted(email)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(antwort, "$.token");
    }

    public static Long erfasseParkplatz(MockMvc mockMvc, String token, String preisProStunde) throws Exception {
        String antwort = mockMvc.perform(mitToken(post("/api/parkplaetze"), token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(parkplatzJson("Bahnhofstrasse", "8001", "Zürich", preisProStunde)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(antwort, "$.id")).longValue();
    }

    public static String parkplatzJson(String strasse, String plz, String ort, String preisProStunde) {
        return """
                {"strasse": "%s", "hausnummer": "5", "plz": "%s", "ort": "%s", "platznummer": "12",
                 "preisProStunde": %s, "beschreibung": "Tiefgarage"}
                """.formatted(strasse, plz, ort, preisProStunde);
    }

    public static MockHttpServletRequestBuilder mitToken(MockHttpServletRequestBuilder request, String token) {
        return request.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
    }
}
