package ro.iss.speedrun.presentation.dto;

import jakarta.validation.constraints.*;
import lombok.*;

/**
 * DTO pentru formularul de trimitere/editare run (UC5, UC9).
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class RunDto {

    @NotBlank(message = "Jocul este obligatoriu")
    @Size(max = 100)
    private String joc;

    @NotBlank(message = "Categoria este obligatorie")
    @Size(max = 50)
    private String categorie;

    @NotNull(message = "Timpul este obligatoriu")
    @Positive(message = "Timpul trebuie sa fie pozitiv")
    private Integer timpSecunde;

    @Size(max = 30)
    private String platforma;

    @Size(max = 500)
    private String linkVideo;

    private String observatii;
}
