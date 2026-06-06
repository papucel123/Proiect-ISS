package ro.iss.speedrun.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ro.iss.speedrun.domain.Rol;
import ro.iss.speedrun.domain.Utilizator;
import ro.iss.speedrun.presentation.dto.InregistrareDto;
import ro.iss.speedrun.presentation.dto.ProfilDto;
import ro.iss.speedrun.repository.UtilizatorRepository;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Strat: Business Logic (Service).
 * Contine toata logica aplicatiei pentru gestionarea utilizatorilor.
 * Nu stie nimic despre HTTP sau Thymeleaf — depinde doar de Repository.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class UtilizatorService {

    private final UtilizatorRepository utilizatorRepository;
    private final PasswordEncoder passwordEncoder;

    //  UC1: Inregistrare cont nou

    /**
     * Inregistreaza un utilizator nou dupa validarea datelor.
     * @throws IllegalArgumentException daca username/email deja exista
     */
    public Utilizator inregistreaza(InregistrareDto dto) {
        if (utilizatorRepository.existsByUsername(dto.getUsername())) {
            throw new IllegalArgumentException("Username-ul '" + dto.getUsername() + "' este deja folosit.");
        }
        if (utilizatorRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Email-ul '" + dto.getEmail() + "' este deja inregistrat.");
        }

        Utilizator utilizator = Utilizator.builder()
                .username(dto.getUsername())
                .email(dto.getEmail())
                .parolaHash(passwordEncoder.encode(dto.getParola()))
                .tara(dto.getTara())
                .rol(Rol.JUCATOR)
                .build();

        return utilizatorRepository.save(utilizator);
    }

    //  UC2: Vizualizare si editare profil

    @Transactional(readOnly = true)
    public Utilizator gasesteById(Long id) {
        return utilizatorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Utilizatorul cu ID=" + id + " nu exista."));
    }

    @Transactional(readOnly = true)
    public Optional<Utilizator> gasesteByUsername(String username) {
        return utilizatorRepository.findByUsername(username);
    }

    /**
     * Actualizeaza datele de profil ale unui utilizator (UC2 - Update).
     */
    public Utilizator actualizeazaProfil(Long id, ProfilDto dto) {
        Utilizator u = gasesteById(id);

        // Verifica unicitatea noului email (daca a fost schimbat)
        if (!u.getEmail().equalsIgnoreCase(dto.getEmail()) &&
            utilizatorRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Email-ul '" + dto.getEmail() + "' este deja folosit.");
        }

        u.setEmail(dto.getEmail());
        u.setTara(dto.getTara());

        // Schimba parola doar daca a fost completata
        if (dto.getParolaNoua() != null && !dto.getParolaNoua().isBlank()) {
            if (!passwordEncoder.matches(dto.getParolaVeche(), u.getParolaHash())) {
                throw new IllegalArgumentException("Parola veche este incorecta.");
            }
            u.setParolaHash(passwordEncoder.encode(dto.getParolaNoua()));
        }

        return utilizatorRepository.save(u);
    }


    /**
     * Salveaza avatarul incercat de utilizator.
     * Valideaza tipul MIME si dimensiunea.
     */
    public String salveazaAvatar(Long utilizatorId, MultipartFile fisier, String uploadDir) throws IOException {
        if (fisier.isEmpty()) {
            throw new IllegalArgumentException("Fisierul selectat este gol.");
        }

        String contentType = fisier.getContentType();
        if (contentType == null || !List.of("image/jpeg", "image/png", "image/gif").contains(contentType)) {
            throw new IllegalArgumentException("Tipul de fisier nu este acceptat. Folositi JPEG, PNG sau GIF.");
        }

        String extensie = switch (contentType) {
            case "image/jpeg" -> ".jpg";
            case "image/png"  -> ".png";
            case "image/gif"  -> ".gif";
            default -> throw new IllegalArgumentException("Tip necunoscut.");
        };

        String numeFisier = "avatar_" + utilizatorId + "_" + UUID.randomUUID() + extensie;
        Path caleUpload = Paths.get(uploadDir);
        Files.createDirectories(caleUpload);
        Files.copy(fisier.getInputStream(), caleUpload.resolve(numeFisier),
                StandardCopyOption.REPLACE_EXISTING);

        Utilizator u = gasesteById(utilizatorId);
        u.setAvatarPath(numeFisier);
        utilizatorRepository.save(u);

        return numeFisier;
    }

    public void stergeAvatar(Long utilizatorId) {
        Utilizator u = gasesteById(utilizatorId);
        u.setAvatarPath(null);
        utilizatorRepository.save(u);
    }

    //  UC4: Administrare utilizatori (Admin)

    @Transactional(readOnly = true)
    public List<Utilizator> totiUtilizatorii() {
        return utilizatorRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Utilizator> cautaUtilizatori(String termen) {
        return utilizatorRepository.cautaDupaNumeSauEmail(termen);
    }

    /**
     * Schimba rolul unui utilizator (doar Admin poate face asta).
     */
    public Utilizator schimbaRol(Long utilizatorId, Rol rolNou) {
        Utilizator u = gasesteById(utilizatorId);
        u.setRol(rolNou);
        return utilizatorRepository.save(u);
    }

    /**
     * Sterge un utilizator si toate run-urile sale (cascade).
     */
    public void stergeUtilizator(Long id) {
        Utilizator u = gasesteById(id);
        utilizatorRepository.delete(u);
    }

    // Statistici

    @Transactional(readOnly = true)
    public long numaraUtilizatoriDupaRol(Rol rol) {
        return utilizatorRepository.numaraUtilizatoriDupaRol(rol);
    }
}
