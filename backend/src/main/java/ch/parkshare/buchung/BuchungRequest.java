package ch.parkshare.buchung;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record BuchungRequest(@NotNull Long parkplatzId, @NotNull LocalDateTime startZeit,
                             @NotNull LocalDateTime endZeit) {
}
