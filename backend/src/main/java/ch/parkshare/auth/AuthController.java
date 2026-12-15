package ch.parkshare.auth;

import ch.parkshare.benutzer.BenutzerResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/registrieren")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse registrieren(@Valid @RequestBody RegistrierenRequest request) {
        return authService.registrieren(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public BenutzerResponse me(@AktuelleBenutzerId Long benutzerId) {
        return authService.me(benutzerId);
    }
}
