package ch.parkshare.parkplatz;

import ch.parkshare.benutzer.Benutzer;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.hibernate.annotations.Generated;

@Entity
@Table(name = "parkplatz")
public class Parkplatz {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "besitzer_id", nullable = false, updatable = false)
    private Benutzer besitzer;

    @Column(nullable = false)
    private String strasse;

    private String hausnummer;

    @Column(nullable = false)
    private String plz;

    @Column(nullable = false)
    private String ort;

    private String platznummer;

    @Column(name = "preis_pro_stunde", nullable = false)
    private BigDecimal preisProStunde;

    private String beschreibung;

    @Column(nullable = false)
    private boolean aktiv = true;

    @Generated
    @Column(name = "erstellt_am", insertable = false, updatable = false)
    private LocalDateTime erstelltAm;

    protected Parkplatz() {
    }

    public Parkplatz(Benutzer besitzer, String strasse, String hausnummer, String plz, String ort,
                     String platznummer, BigDecimal preisProStunde, String beschreibung) {
        this.besitzer = besitzer;
        aktualisieren(strasse, hausnummer, plz, ort, platznummer, preisProStunde, beschreibung);
    }

    public void aktualisieren(String strasse, String hausnummer, String plz, String ort,
                              String platznummer, BigDecimal preisProStunde, String beschreibung) {
        this.strasse = strasse;
        this.hausnummer = hausnummer;
        this.plz = plz;
        this.ort = ort;
        this.platznummer = platznummer;
        this.preisProStunde = preisProStunde;
        this.beschreibung = beschreibung;
    }

    public void deaktivieren() {
        this.aktiv = false;
    }

    public boolean gehoertZu(Long benutzerId) {
        return besitzer.getId().equals(benutzerId);
    }

    public Long getId() {
        return id;
    }

    public Benutzer getBesitzer() {
        return besitzer;
    }

    public String getStrasse() {
        return strasse;
    }

    public String getHausnummer() {
        return hausnummer;
    }

    public String getPlz() {
        return plz;
    }

    public String getOrt() {
        return ort;
    }

    public String getPlatznummer() {
        return platznummer;
    }

    public BigDecimal getPreisProStunde() {
        return preisProStunde;
    }

    public String getBeschreibung() {
        return beschreibung;
    }

    public boolean isAktiv() {
        return aktiv;
    }

    public LocalDateTime getErstelltAm() {
        return erstelltAm;
    }
}
