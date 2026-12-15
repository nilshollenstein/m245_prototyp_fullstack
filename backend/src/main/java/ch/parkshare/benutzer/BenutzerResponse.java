package ch.parkshare.benutzer;

public record BenutzerResponse(Long id, String email, String vorname, String nachname) {

    public static BenutzerResponse von(Benutzer benutzer) {
        return new BenutzerResponse(benutzer.getId(), benutzer.getEmail(), benutzer.getVorname(),
                benutzer.getNachname());
    }
}
