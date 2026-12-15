package ch.parkshare.common;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@WebMvcTest(GlobalExceptionHandlerTest.FehlerController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandlerTest.FehlerController.class)
class GlobalExceptionHandlerTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void validierungsfehlerLiefern400MitFeldern() throws Exception {
        mockMvc.perform(post("/test/validierung").contentType(MediaType.APPLICATION_JSON)
                        .header("Accept-Language", "en")
                        .content("{\"name\": \"\", \"preis\": -1}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fehler.name").value("darf nicht leer sein"))
                .andExpect(jsonPath("$.fehler.preis").exists());
    }

    @Test
    void ungueltigesJsonLiefert400AufDeutsch() throws Exception {
        mockMvc.perform(post("/test/validierung").contentType(MediaType.APPLICATION_JSON).content("{kaputt"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Die Anfrage enthält ungültiges JSON oder einen ungültigen Wert."));
    }

    @Test
    void springStandardfehlerHabenDeutscheMeldungen() throws Exception {
        mockMvc.perform(get("/test/zahl/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Der Wert abc ist für id ungültig."));
        mockMvc.perform(post("/test/fehler/x"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.detail").value("Die Methode POST wird hier nicht unterstützt."));
        mockMvc.perform(post("/test/validierung").contentType(MediaType.TEXT_PLAIN).content("x"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.detail").value(
                        "Der Content-Type text/plain wird nicht unterstützt, bitte application/json verwenden."));
        mockMvc.perform(get("/gibt-es-nicht"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Diese Adresse gibt es nicht."));
    }

    @Test
    void fachlicheFehlerLiefernPassendeStatuscodes() throws Exception {
        pruefe("bad-request", 400, "Ungültig");
        pruefe("forbidden", 403, "Verboten");
        pruefe("not-found", 404, "Nicht gefunden");
        pruefe("conflict", 409, "Konflikt");
    }

    @Test
    void unerwarteteFehlerVerratenKeineDetails() throws Exception {
        mockMvc.perform(get("/test/fehler/unerwartet"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("Ein unerwarteter Fehler ist aufgetreten."));
    }

    private void pruefe(String art, int status, String detail) throws Exception {
        mockMvc.perform(get("/test/fehler/" + art))
                .andExpect(status().is(status))
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(status))
                .andExpect(jsonPath("$.detail").value(detail));
    }

    record TestRequest(@NotBlank String name, @Positive BigDecimal preis) {
    }

    @RestController
    static class FehlerController {

        @PostMapping("/test/validierung")
        void validierung(@Valid @RequestBody TestRequest request) {
        }

        @GetMapping("/test/zahl/{id}")
        void zahl(@PathVariable Long id) {
        }

        @GetMapping("/test/fehler/{art}")
        void fehler(@PathVariable String art) {
            switch (art) {
                case "bad-request" -> throw new BadRequestException("Ungültig");
                case "forbidden" -> throw new ForbiddenException("Verboten");
                case "not-found" -> throw new NotFoundException("Nicht gefunden");
                case "conflict" -> throw new ConflictException("Konflikt");
                default -> throw new IllegalStateException("geheime Interna");
            }
        }
    }
}
