package ro.iss.speedrun.service;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import ro.iss.speedrun.domain.*;
import ro.iss.speedrun.presentation.dto.*;
import ro.iss.speedrun.repository.*;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Teste unitare pentru stratul de Business Logic.
 * Se foloseste Mockito pentru a izola serviciile de baza de date.
 */
@ExtendWith(MockitoExtension.class)
class ServiceTests {

    //  UtilizatorService tests

    @Nested
    @DisplayName("UtilizatorService – inregistrare")
    class UtilizatorServiceTest {

        @Mock UtilizatorRepository utilizatorRepository;
        @Mock PasswordEncoder passwordEncoder;
        @InjectMocks UtilizatorService utilizatorService;

        @Test
        @DisplayName("Inregistrarea reuseste cu date valide")
        void inregistrare_dateValide_salveazaUtilizator() {
            InregistrareDto dto = new InregistrareDto(
                    "testuser", "test@test.ro", "parola123", "parola123", "ro");

            when(utilizatorRepository.existsByUsername("testuser")).thenReturn(false);
            when(utilizatorRepository.existsByEmail("test@test.ro")).thenReturn(false);
            when(passwordEncoder.encode("parola123")).thenReturn("$2a$hash");
            when(utilizatorRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Utilizator rezultat = utilizatorService.inregistreaza(dto);

            assertThat(rezultat.getUsername()).isEqualTo("testuser");
            assertThat(rezultat.getRol()).isEqualTo(Rol.JUCATOR);
            verify(utilizatorRepository).save(any(Utilizator.class));
        }

        @Test
        @DisplayName("Inregistrarea esueaza daca username e deja folosit")
        void inregistrare_usernameExistent_aruncaExceptie() {
            InregistrareDto dto = new InregistrareDto(
                    "admin", "alt@test.ro", "parola123", "parola123", "ro");

            when(utilizatorRepository.existsByUsername("admin")).thenReturn(true);

            assertThatThrownBy(() -> utilizatorService.inregistreaza(dto))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Username-ul");
        }

        @Test
        @DisplayName("Inregistrarea esueaza daca email e deja folosit")
        void inregistrare_emailExistent_aruncaExceptie() {
            InregistrareDto dto = new InregistrareDto(
                    "usernou", "admin@speedrun.ro", "parola123", "parola123", "ro");

            when(utilizatorRepository.existsByUsername("usernou")).thenReturn(false);
            when(utilizatorRepository.existsByEmail("admin@speedrun.ro")).thenReturn(true);

            assertThatThrownBy(() -> utilizatorService.inregistreaza(dto))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Email-ul");
        }

        @Test
        @DisplayName("schimbaRol actualizeaza rolul corect")
        void schimbaRol_utilizatorExistent_actualizeazaRolul() {
            Utilizator u = Utilizator.builder()
                    .id(1L).username("user").email("u@t.ro")
                    .parolaHash("hash").rol(Rol.JUCATOR).build();

            when(utilizatorRepository.findById(1L)).thenReturn(Optional.of(u));
            when(utilizatorRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Utilizator rezultat = utilizatorService.schimbaRol(1L, Rol.MODERATOR);

            assertThat(rezultat.getRol()).isEqualTo(Rol.MODERATOR);
        }
    }

    //  RunService tests

    @Nested
    @DisplayName("RunService – operatii CRUD")
    class RunServiceTest {

        @Mock RunRepository runRepository;
        @Mock UtilizatorRepository utilizatorRepository;
        @InjectMocks RunService runService;

        private Utilizator utilizatorTest;

        @BeforeEach
        void setUp() {
            utilizatorTest = Utilizator.builder()
                    .id(1L).username("speedgamer").email("s@s.ro")
                    .parolaHash("hash").rol(Rol.JUCATOR).build();
        }

        @Test
        @DisplayName("trimiteRun creeaza un run neaprobat")
        void trimiteRun_dateValide_creeazaRunNeaprobat() {
            RunDto dto = new RunDto("Super Mario Bros", "Any%", 299, "NES",
                    "https://yt.com/v1", null);

            when(utilizatorRepository.findByUsername("speedgamer")).thenReturn(Optional.of(utilizatorTest));
            when(runRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Run run = runService.trimiteRun(dto, "speedgamer");

            assertThat(run.getVerificat()).isFalse();
            assertThat(run.getTimpFormatat()).isEqualTo("4:59");
            assertThat(run.getJoc()).isEqualTo("Super Mario Bros");
        }

        @Test
        @DisplayName("aprobRun seteaza verificat=true")
        void aprobRun_runExistent_seteazaVerificat() {
            Run run = Run.builder().id(1L).joc("Celeste").categorie("Any%")
                    .timpSecunde(2160).timpFormatat("36:00").verificat(false)
                    .utilizator(utilizatorTest).build();

            when(runRepository.findById(1L)).thenReturn(Optional.of(run));
            when(runRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Run rezultat = runService.aprobRun(1L);

            assertThat(rezultat.getVerificat()).isTrue();
        }

        @Test
        @DisplayName("stergeRun esueaza daca utilizatorul nu e proprietar")
        void stergeRun_altUtilizator_aruncaSecurityException() {
            Utilizator altUser = Utilizator.builder()
                    .id(2L).username("altuser").email("alt@t.ro")
                    .parolaHash("hash").rol(Rol.JUCATOR).build();
            Run run = Run.builder().id(1L).verificat(false)
                    .joc("Mario").categorie("Any%").timpSecunde(300).timpFormatat("5:00")
                    .utilizator(utilizatorTest).build();

            when(runRepository.findById(1L)).thenReturn(Optional.of(run));
            when(utilizatorRepository.findByUsername("altuser")).thenReturn(Optional.of(altUser));

            assertThatThrownBy(() -> runService.stergeRun(1L, "altuser"))
                    .isInstanceOf(SecurityException.class);
        }

        @Test
        @DisplayName("Run.formateazaTimp returneaza format corect")
        void formateazaTimp_valoriDiferite_returneazaFormatCorect() {
            assertThat(Run.formateazaTimp(299)).isEqualTo("4:59");
            assertThat(Run.formateazaTimp(3600)).isEqualTo("1:00:00");
            assertThat(Run.formateazaTimp(3723)).isEqualTo("1:02:03");
            assertThat(Run.formateazaTimp(60)).isEqualTo("1:00");
        }
    }
}
