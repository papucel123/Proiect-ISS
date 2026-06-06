package ro.iss.speedrun.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ro.iss.speedrun.domain.Rol;
import ro.iss.speedrun.domain.Utilizator;

import java.util.List;
import java.util.Optional;

/**
 * Strat: Data Access (Repository).
 * Spring Data JPA genereaza automat implementarea prin Hibernate ORM.
 * Nu se scrie SQL manual — Hibernate traduce metodele in query-uri.
 */
@Repository
public interface UtilizatorRepository extends JpaRepository<Utilizator, Long> {

    Optional<Utilizator> findByUsername(String username);

    Optional<Utilizator> findByEmail(String email);

    Optional<Utilizator> findByRememberToken(String token);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    List<Utilizator> findByRol(Rol rol);

    /** JPQL custom query – cautare dupa username sau email (case-insensitive) */
    @Query("SELECT u FROM Utilizator u WHERE " +
           "LOWER(u.username) LIKE LOWER(CONCAT('%', :termen, '%')) OR " +
           "LOWER(u.email)    LIKE LOWER(CONCAT('%', :termen, '%'))")
    List<Utilizator> cautaDupaNumeSauEmail(@Param("termen") String termen);

    /** Numara utilizatorii dupa rol */
    @Query("SELECT COUNT(u) FROM Utilizator u WHERE u.rol = :rol")
    long numaraUtilizatoriDupaRol(@Param("rol") Rol rol);
}
