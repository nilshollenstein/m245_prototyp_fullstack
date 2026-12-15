package ch.parkshare.benutzer;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import org.hibernate.annotations.Generated;

@Entity
@Table(name = "benutzer")
public class Benutzer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "passwort_hash", nullable = false)
    private String passwortHash;

    @Column(nullable = false)
    private String vorname;

    @Column(nullable = false)
    private String nachname;

    @Generated
    @Column(name = "erstellt_am", insertable = false, updatable = false)
    private LocalDateTime erstelltAm;

    protected Benutzer() {
    }

    public Benutzer(String email, String passwortHash, String vorname, String nachname) {
        this.email = email;
        this.passwortHash = passwortHash;
        this.vorname = vorname;
        this.nachname = nachname;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswortHash() {
        return passwortHash;
    }

    public String getVorname() {
        return vorname;
    }

    public String getNachname() {
        return nachname;
    }

    public LocalDateTime getErstelltAm() {
        return erstelltAm;
    }
}
