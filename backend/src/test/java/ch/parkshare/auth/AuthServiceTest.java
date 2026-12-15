package ch.parkshare.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ch.parkshare.benutzer.Benutzer;
import ch.parkshare.benutzer.BenutzerRepository;
import ch.parkshare.common.ConflictException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    BenutzerRepository benutzerRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    @Mock
    JwtService jwtService;

    @InjectMocks
    AuthService authService;

    @Test
    void registrierenSpeichertNormalisierteEmailUndPasswortHash() {
        when(benutzerRepository.existsByEmail("anna@test.ch")).thenReturn(false);
        when(passwordEncoder.encode("geheim123")).thenReturn("hash");
        when(benutzerRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(jwtService.erstelleToken(any())).thenReturn("token");

        AuthResponse antwort = authService.registrieren(
                new RegistrierenRequest(" Anna@Test.CH ", "geheim123", "Anna", "Muster"));

        ArgumentCaptor<Benutzer> gespeichert = ArgumentCaptor.forClass(Benutzer.class);
        verify(benutzerRepository).save(gespeichert.capture());
        assertThat(gespeichert.getValue().getEmail()).isEqualTo("anna@test.ch");
        assertThat(gespeichert.getValue().getPasswortHash()).isEqualTo("hash");
        assertThat(antwort.token()).isEqualTo("token");
    }

    @Test
    void registrierenMitVorhandenerEmailWirftKonflikt() {
        when(benutzerRepository.existsByEmail("anna@test.ch")).thenReturn(true);

        assertThatThrownBy(() -> authService.registrieren(
                new RegistrierenRequest("anna@test.ch", "geheim123", "Anna", "Muster")))
                .isInstanceOf(ConflictException.class);
        verify(benutzerRepository, never()).save(any());
    }

    @Test
    void loginMitFalschemPasswortWirdAbgelehnt() {
        Benutzer anna = new Benutzer("anna@test.ch", "hash", "Anna", "Muster");
        when(benutzerRepository.findByEmail("anna@test.ch")).thenReturn(Optional.of(anna));
        when(passwordEncoder.matches("falsch", "hash")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(new LoginRequest("anna@test.ch", "falsch")))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void loginMitUnbekannterEmailWirdAbgelehnt() {
        when(benutzerRepository.findByEmail("niemand@test.ch")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("niemand@test.ch", "egal")))
                .isInstanceOf(BadCredentialsException.class);
    }
}
