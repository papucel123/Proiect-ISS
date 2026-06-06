package ro.iss.speedrun.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entitate de domeniu: Utilizator.
 * Mapat prin Hibernate ORM la tabela "utilizatori" din PostgreSQL.
 *
 * Strat: Domain (entitati)
 */
@Entity
@Table(name = "utilizatori",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "username"),
                @UniqueConstraint(columnNames = "email")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"parolaHash", "runs"})
public class Utilizator {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Username-ul este obligatoriu")
    @Size(min = 3, max = 50, message = "Username-ul trebuie sa aiba intre 3 si 50 de caractere")
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @NotBlank(message = "Email-ul este obligatoriu")
    @Email(message = "Email invalid")
    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "parola_hash", nullable = false, length = 255)
    private String parolaHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private Rol rol = Rol.JUCATOR;

    @Size(max = 10)
    @Column(length = 10)
    private String tara;

    @Column(name = "avatar_path", length = 255)
    private String avatarPath;

    @Column(name = "remember_token", length = 64)
    private String rememberToken;

    @Column(name = "creat_la", updatable = false)
    @Builder.Default
    private LocalDateTime creatLa = LocalDateTime.now();

    @Column(name = "actualizat")
    @Builder.Default
    private LocalDateTime actualizat = LocalDateTime.now();

    /** Relatia 1:N cu Run — un utilizator poate avea mai multe run-uri */
    @OneToMany(mappedBy = "utilizator", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Run> runs = new ArrayList<>();

    @PreUpdate
    public void preUpdate() {
        this.actualizat = LocalDateTime.now();
    }



    public void adaugaRun(Run run) {
        runs.add(run);
        run.setUtilizator(this);
    }

    public void eliminaRun(Run run) {
        runs.remove(run);
        run.setUtilizator(null);
    }

    public boolean esteAdmin() {
        return Rol.ADMIN.equals(this.rol);
    }

    public boolean esteModerator() {
        return Rol.MODERATOR.equals(this.rol) || esteAdmin();
    }
}
