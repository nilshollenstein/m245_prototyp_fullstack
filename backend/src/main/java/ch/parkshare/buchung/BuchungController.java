package ch.parkshare.buchung;

import ch.parkshare.auth.AktuelleBenutzerId;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class BuchungController {

    private final BuchungService buchungService;

    public BuchungController(BuchungService buchungService) {
        this.buchungService = buchungService;
    }

    @PostMapping("/buchungen")
    @ResponseStatus(HttpStatus.CREATED)
    public BuchungResponse buchen(@AktuelleBenutzerId Long benutzerId, @Valid @RequestBody BuchungRequest request) {
        return buchungService.buchen(benutzerId, request);
    }

    @GetMapping("/buchungen/meine")
    public List<BuchungResponse> meine(@AktuelleBenutzerId Long benutzerId) {
        return buchungService.meine(benutzerId);
    }

    @GetMapping("/parkplaetze/{id:\\d+}/buchungen")
    public List<BuchungResponse> buchungenVonParkplatz(@AktuelleBenutzerId Long benutzerId, @PathVariable Long id) {
        return buchungService.buchungenVonParkplatz(benutzerId, id);
    }

    @GetMapping("/parkplaetze/{id:\\d+}/einnahmen")
    public EinnahmenResponse einnahmen(@AktuelleBenutzerId Long benutzerId, @PathVariable Long id) {
        return buchungService.einnahmen(benutzerId, id);
    }

    @SecurityRequirements
    @GetMapping("/parkplaetze/{id:\\d+}/belegung")
    public List<BelegungResponse> belegung(@PathVariable Long id) {
        return buchungService.belegung(id);
    }
}
