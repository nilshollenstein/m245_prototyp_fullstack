package ch.parkshare.buchung;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BuchungRepository extends JpaRepository<Buchung, Long> {

    @Query("""
            select count(b) > 0 from Buchung b
            where b.parkplatz.id = :parkplatzId
              and b.startZeit < :endZeit
              and b.endZeit > :startZeit
            """)
    boolean existiertUeberschneidung(@Param("parkplatzId") Long parkplatzId,
                                     @Param("startZeit") LocalDateTime startZeit,
                                     @Param("endZeit") LocalDateTime endZeit);

    @EntityGraph(attributePaths = {"parkplatz", "mieter"})
    List<Buchung> findByMieterIdOrderByStartZeitDesc(Long mieterId);

    @EntityGraph(attributePaths = {"parkplatz", "mieter"})
    List<Buchung> findByParkplatzIdOrderByStartZeitAsc(Long parkplatzId);

    List<Buchung> findByParkplatzIdAndEndZeitAfterOrderByStartZeitAsc(Long parkplatzId, LocalDateTime zeitpunkt);

    @Query("""
            select new ch.parkshare.buchung.EinnahmenSumme(count(b), sum(b.gesamtpreis))
            from Buchung b
            where b.parkplatz.id = :parkplatzId
            """)
    EinnahmenSumme summiereEinnahmen(@Param("parkplatzId") Long parkplatzId);
}
