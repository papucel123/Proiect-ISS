package ro.iss.speedrun.presentation.dto;

import jakarta.validation.constraints.*;
import lombok.*;

/**
 * DTO pentru formularul de inregistrare (UC1).
 * Strat: Presentation (transfer de date intre Controller si View)
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class InregistrareDto {

    @NotBlank(message = "Username-ul este obligatoriu")
    @Size(min = 3, max = 50, message = "Username-ul trebuie sa aiba intre 3 si 50 de caractere")
    private String username;

    @NotBlank(message = "Email-ul este obligatoriu")
    @Email(message = "Introduceti un email valid")
    private String email;

    @NotBlank(message = "Parola este obligatorie")
    @Size(min = 6, message = "Parola trebuie sa aiba cel putin 6 caractere")
    private String parola;

    @NotBlank(message = "Confirmati parola")
    private String confirmaParola;

    @Size(max = 10)
    private String tara;

    public boolean paroleleCoincid() {
        return parola != null && parola.equals(confirmaParola);
    }
}
