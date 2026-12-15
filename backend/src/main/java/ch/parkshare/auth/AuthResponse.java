package ch.parkshare.auth;

import ch.parkshare.benutzer.BenutzerResponse;

public record AuthResponse(String token, BenutzerResponse benutzer) {
}
