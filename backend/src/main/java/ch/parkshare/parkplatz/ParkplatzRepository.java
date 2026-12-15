package ch.parkshare.parkplatz;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ParkplatzRepository extends JpaRepository<Parkplatz, Long> {

    @Query("""
            select p from Parkplatz p
            where p.aktiv = true
              and (:ort is null or lower(p.ort) like lower(concat('%', :ort, '%')))
              and (:plz is null or p.plz = :plz)
            order by p.erstelltAm desc, p.id desc
            """)
    List<Parkplatz> sucheAktive(@Param("ort") String ort, @Param("plz") String plz);

    Optional<Parkplatz> findByIdAndAktivTrue(Long id);

    List<Parkplatz> findByBesitzerIdOrderByErstelltAmDescIdDesc(Long besitzerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Parkplatz p where p.id = :id")
    Optional<Parkplatz> findByIdMitSperre(@Param("id") Long id);
}
