package ch.parkshare.buchung;

import java.time.LocalDateTime;

public record BelegungResponse(LocalDateTime startZeit, LocalDateTime endZeit) {
}
