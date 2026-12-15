package ch.parkshare.parkplatz;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ParkplatzRequest(
        @NotBlank @Size(max = 255) String strasse,
        @Size(max = 20) String hausnummer,
        @NotBlank @Pattern(regexp = "\\d{4}", message = "muss aus 4 Ziffern bestehen") String plz,
        @NotBlank @Size(max = 100) String ort,
        @Size(max = 20) String platznummer,
        @NotNull @PositiveOrZero @Digits(integer = 8, fraction = 2) BigDecimal preisProStunde,
        @Size(max = 2000) String beschreibung) {
}
