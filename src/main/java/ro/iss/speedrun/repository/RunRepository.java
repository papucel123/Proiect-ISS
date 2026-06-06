package ro.iss.speedrun.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ro.iss.speedrun.domain.Run;
import ro.iss.speedrun.domain.Utilizator;

import java.util.List;

/**
 * Strat: Data Access (Repository).
 * Toate operatiile CRUD + query-uri custom pentru tabela "runs".
 */
@Repository
public interface RunRepository extends JpaRepository<Run, Long> {

    /** Toate run-urile unui utilizator, sortate dupa timp */
    List<Run> findByUtilizatorOrderByTimpSecundeAsc(Utilizator utilizator);

    /** Run-urile verificate ale unui utilizator */
    List<Run> findByUtilizatorAndVerificatTrueOrderByTimpSecundeAsc(Utilizator utilizator);

    /** Toate run-urile verificate (clasament public) */
    List<Run> findByVerificatTrueOrderByTimpSecundeAsc();

    /** Run-urile neconfirmate (pentru moderatori) */
    List<Run> findByVerificatFalseOrderByCreatLaDesc();

    /** Clasament per joc + categorie – cel mai rapid run per utilizator */
    @Query("""
            SELECT r FROM Run r
            WHERE r.joc = :joc AND r.categorie = :categorie AND r.verificat = true
            AND r.timpSecunde = (
                SELECT MIN(r2.timpSecunde) FROM Run r2
                WHERE r2.utilizator = r.utilizator
                  AND r2.joc = :joc AND r2.categorie = :categorie AND r2.verificat = true
            )
            ORDER BY r.timpSecunde ASC
            """)
    List<Run> clasamentPerJocSiCategorie(@Param("joc") String joc,
                                          @Param("categorie") String categorie);

    /** Lista jocurilor distincte din baza de date */
    @Query("SELECT DISTINCT r.joc FROM Run r ORDER BY r.joc ASC")
    List<String> joculriDistincte();

    /** Categoriile distincte pentru un joc */
    @Query("SELECT DISTINCT r.categorie FROM Run r WHERE r.joc = :joc ORDER BY r.categorie ASC")
    List<String> categoriiPentruJoc(@Param("joc") String joc);

    /** Numara run-urile verificate ale unui utilizator */
    long countByUtilizatorAndVerificatTrue(Utilizator utilizator);

    /** Run-urile cu paginare (pentru admin) */
    Page<Run> findAll(Pageable pageable);

    /** Cautare run-uri dupa joc (case-insensitive) */
    @Query("SELECT r FROM Run r WHERE LOWER(r.joc) LIKE LOWER(CONCAT('%', :termen, '%'))")
    List<Run> cautaDupaJoc(@Param("termen") String termen);
}
