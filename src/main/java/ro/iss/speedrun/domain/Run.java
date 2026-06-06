package ro.iss.speedrun.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Entitate de domeniu: Run (inregistrare speedrun).
 * Relatia N:1 cu Utilizator.
 *
 * Strat: Domain (entitati)
 */
@Entity
@Table(name = "runs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "utilizator")
public class Run {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Relatia N:1 – mai multe run-uri apartin unui utilizator */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "utilizator_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_runs_utilizatori"))
    private Utilizator utilizator;

    @NotBlank(message = "Jocul este obligatoriu")
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String joc;

    @NotBlank(message = "Categoria este obligatorie")
    @Size(max = 50)
    @Column(nullable = false, length = 50)
    private String categorie;

    @Positive(message = "Timpul trebuie sa fie pozitiv")
    @Column(name = "timp_secunde", nullable = false)
    private Integer timpSecunde;

    @Column(name = "timp_formatat", nullable = false, length = 20)
    private String timpFormatat;

    @Size(max = 30)
    @Column(length = 30)
    private String platforma;

    @Size(max = 500)
    @Column(name = "link_video", length = 500)
    private String linkVideo;

    @Column(columnDefinition = "TEXT")
    private String observatii;

    @Builder.Default
    @Column(nullable = false)
    private Boolean verificat = false;

    @Column(name = "creat_la", updatable = false)
    @Builder.Default
    private LocalDateTime creatLa = LocalDateTime.now();



    /**
     * Formateaza numarul de secunde in format h:mm:ss.
     * Exemplu: 3723 -> "1:02:03"
     */
    public static String formateazaTimp(int secunde) {
        int ore = secunde / 3600;
        int minute = (secunde % 3600) / 60;
        int sec = secunde % 60;
        if (ore > 0) {
            return String.format("%d:%02d:%02d", ore, minute, sec);
        } else {
            return String.format("%d:%02d", minute, sec);
        }
    }
}
