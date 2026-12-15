package ch.parkshare.auth;

import ch.parkshare.common.MaxUtf8Bytes;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistrierenRequest(
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(min = 8) @MaxUtf8Bytes(72) String passwort,
        @NotBlank @Size(max = 100) String vorname,
        @NotBlank @Size(max = 100) String nachname) {
}
