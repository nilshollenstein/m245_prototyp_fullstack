package ch.parkshare.parkplatz;

import ch.parkshare.auth.AktuelleBenutzerId;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/parkplaetze")
public class ParkplatzController {

    private final ParkplatzService parkplatzService;

    public ParkplatzController(ParkplatzService parkplatzService) {
        this.parkplatzService = parkplatzService;
    }

    @SecurityRequirements
    @GetMapping
    public List<ParkplatzResponse> suche(@RequestParam(required = false) String ort,
                                         @RequestParam(required = false) String plz) {
        return parkplatzService.suche(ort, plz);
    }

    @SecurityRequirements
    @GetMapping("/{id:\\d+}")
    public ParkplatzResponse findeAktiven(@PathVariable Long id) {
        return parkplatzService.findeAktiven(id);
    }

    @GetMapping("/meine")
    public List<ParkplatzResponse> meine(@AktuelleBenutzerId Long benutzerId) {
        return parkplatzService.meine(benutzerId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ParkplatzResponse erfassen(@AktuelleBenutzerId Long benutzerId,
                                      @Valid @RequestBody ParkplatzRequest request) {
        return parkplatzService.erfassen(benutzerId, request);
    }

    @PutMapping("/{id:\\d+}")
    public ParkplatzResponse bearbeiten(@AktuelleBenutzerId Long benutzerId, @PathVariable Long id,
                                        @Valid @RequestBody ParkplatzRequest request) {
        return parkplatzService.bearbeiten(benutzerId, id, request);
    }

    @DeleteMapping("/{id:\\d+}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void entfernen(@AktuelleBenutzerId Long benutzerId, @PathVariable Long id) {
        parkplatzService.entfernen(benutzerId, id);
    }
}
