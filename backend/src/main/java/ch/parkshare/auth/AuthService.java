package ch.parkshare.auth;

import ch.parkshare.benutzer.Benutzer;
import ch.parkshare.benutzer.BenutzerRepository;
import ch.parkshare.benutzer.BenutzerResponse;
import ch.parkshare.common.ConflictException;
import ch.parkshare.common.NotFoundException;
import java.util.Locale;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final BenutzerRepository benutzerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(BenutzerRepository benutzerRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.benutzerRepository = benutzerRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse registrieren(RegistrierenRequest request) {
        String email = normalisiere(request.email());
        if (benutzerRepository.existsByEmail(email)) {
            throw new ConflictException("Diese E-Mail ist bereits registriert.");
        }
        Benutzer benutzer = benutzerRepository.save(new Benutzer(email,
                passwordEncoder.encode(request.passwort()), request.vorname().trim(), request.nachname().trim()));
        return antwort(benutzer);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        Benutzer benutzer = benutzerRepository.findByEmail(normalisiere(request.email()))
                .filter(b -> passwordEncoder.matches(request.passwort(), b.getPasswortHash()))
                .orElseThrow(() -> new BadCredentialsException("E-Mail oder Passwort ist falsch."));
        return antwort(benutzer);
    }

    @Transactional(readOnly = true)
    public BenutzerResponse me(Long benutzerId) {
        return benutzerRepository.findById(benutzerId)
                .map(BenutzerResponse::von)
                .orElseThrow(() -> new NotFoundException("Benutzer nicht gefunden."));
    }

    private AuthResponse antwort(Benutzer benutzer) {
        return new AuthResponse(jwtService.erstelleToken(benutzer), BenutzerResponse.von(benutzer));
    }

    private static String normalisiere(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
