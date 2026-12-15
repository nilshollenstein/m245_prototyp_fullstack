package ch.parkshare.buchung;

import ch.parkshare.benutzer.Benutzer;
import ch.parkshare.parkplatz.Parkplatz;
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
@Table(name = "buchung")
public class Buchung {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "parkplatz_id", nullable = false, updatable = false)
    private Parkplatz parkplatz;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mieter_id", nullable = false, updatable = false)
    private Benutzer mieter;

    @Column(name = "start_zeit", nullable = false, updatable = false)
    private LocalDateTime startZeit;

    @Column(name = "end_zeit", nullable = false, updatable = false)
    private LocalDateTime endZeit;

    @Column(nullable = false, updatable = false)
    private BigDecimal gesamtpreis;

    @Generated
    @Column(name = "erstellt_am", insertable = false, updatable = false)
    private LocalDateTime erstelltAm;

    protected Buchung() {
    }

    public Buchung(Parkplatz parkplatz, Benutzer mieter, LocalDateTime startZeit, LocalDateTime endZeit,
                   BigDecimal gesamtpreis) {
        this.parkplatz = parkplatz;
        this.mieter = mieter;
        this.startZeit = startZeit;
        this.endZeit = endZeit;
        this.gesamtpreis = gesamtpreis;
    }

    public Long getId() {
        return id;
    }

    public Parkplatz getParkplatz() {
        return parkplatz;
    }

    public Benutzer getMieter() {
        return mieter;
    }

    public LocalDateTime getStartZeit() {
        return startZeit;
    }

    public LocalDateTime getEndZeit() {
        return endZeit;
    }

    public BigDecimal getGesamtpreis() {
        return gesamtpreis;
    }

    public LocalDateTime getErstelltAm() {
        return erstelltAm;
    }
}
