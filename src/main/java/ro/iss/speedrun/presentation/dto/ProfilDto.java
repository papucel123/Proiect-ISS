package ro.iss.speedrun.presentation.dto;

import jakarta.validation.constraints.*;
import lombok.*;

/**
 * DTO pentru editarea profilului (UC2).
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ProfilDto {

    @NotBlank @Email
    private String email;

    @Size(max = 10)
    private String tara;

    private String parolaVeche;

    @Size(min = 6, message = "Parola trebuie sa aiba cel putin 6 caractere")
    private String parolaNoua;

    private String confirmaParolaNoua;
}
