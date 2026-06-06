package ro.iss.speedrun.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.iss.speedrun.domain.Run;
import ro.iss.speedrun.domain.Utilizator;
import ro.iss.speedrun.presentation.dto.RunDto;
import ro.iss.speedrun.repository.RunRepository;
import ro.iss.speedrun.repository.UtilizatorRepository;

import java.util.List;

/**
 * Strat: Business Logic (Service).
 * Toata logica pentru run-uri speedrun:
 * creare, verificare, clasament, stergere.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class RunService {

    private final RunRepository runRepository;
    private final UtilizatorRepository utilizatorRepository;

    //  UC5: Trimitere run nou

    /**
     * Creeaza un run nou pentru utilizatorul autentificat.
     * Calculeaza automat timpul formatat din secunde.
     */
    public Run trimiteRun(RunDto dto, String username) {
        Utilizator utilizator = utilizatorRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Utilizatorul nu a fost gasit."));

        Run run = Run.builder()
                .utilizator(utilizator)
                .joc(dto.getJoc())
                .categorie(dto.getCategorie())
                .timpSecunde(dto.getTimpSecunde())
                .timpFormatat(Run.formateazaTimp(dto.getTimpSecunde()))
                .platforma(dto.getPlatforma())
                .linkVideo(dto.getLinkVideo())
                .observatii(dto.getObservatii())
                .verificat(false)
                .build();

        return runRepository.save(run);
    }

    // ── UC6: Verificare run-uri (Moderator) ─────────────────────────────────

    /**
     * Aproba un run – il marcheaza ca verificat.
     */
    public Run aprobRun(Long runId) {
        Run run = gasesteById(runId);
        run.setVerificat(true);
        return runRepository.save(run);
    }

    /**
     * Respinge (sterge) un run neaprobat.
     */
    public void respingeRun(Long runId) {
        Run run = gasesteById(runId);
        runRepository.delete(run);
    }

    // ── UC7: Vizualizare clasament ──────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<Run> clasamentGeneral() {
        return runRepository.findByVerificatTrueOrderByTimpSecundeAsc();
    }

    @Transactional(readOnly = true)
    public List<Run> clasamentPerJocSiCategorie(String joc, String categorie) {
        return runRepository.clasamentPerJocSiCategorie(joc, categorie);
    }

    @Transactional(readOnly = true)
    public List<String> joculriDisponibile() {
        return runRepository.joculriDistincte();
    }

    @Transactional(readOnly = true)
    public List<String> categoriiPentruJoc(String joc) {
        return runRepository.categoriiPentruJoc(joc);
    }

    // UC8: Run-uri proprii

    @Transactional(readOnly = true)
    public List<Run> runuriUtilizator(String username) {
        Utilizator utilizator = utilizatorRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Utilizatorul nu a fost gasit."));
        return runRepository.findByUtilizatorOrderByTimpSecundeAsc(utilizator);
    }


    /**
     * Actualizeaza un run existent.
     * Doar proprietarul sau un moderator poate edita.
     */
    public Run actualizeazaRun(Long runId, RunDto dto, String usernameLogat) {
        Run run = gasesteById(runId);
        Utilizator logat = utilizatorRepository.findByUsername(usernameLogat)
                .orElseThrow(() -> new IllegalArgumentException("Utilizatorul nu a fost gasit."));

        boolean esteProprietar = run.getUtilizator().getUsername().equals(usernameLogat);
        boolean esteModerator  = logat.esteModerator();

        if (!esteProprietar && !esteModerator) {
            throw new SecurityException("Nu aveti permisiunea de a edita acest run.");
        }

        run.setJoc(dto.getJoc());
        run.setCategorie(dto.getCategorie());
        run.setTimpSecunde(dto.getTimpSecunde());
        run.setTimpFormatat(Run.formateazaTimp(dto.getTimpSecunde()));
        run.setPlatforma(dto.getPlatforma());
        run.setLinkVideo(dto.getLinkVideo());
        run.setObservatii(dto.getObservatii());
        // Editarea reseteaza verificarea
        if (esteProprietar && !esteModerator) {
            run.setVerificat(false);
        }

        return runRepository.save(run);
    }

    // UC10: Stergere run

    public void stergeRun(Long runId, String usernameLogat) {
        Run run = gasesteById(runId);
        Utilizator logat = utilizatorRepository.findByUsername(usernameLogat)
                .orElseThrow(() -> new IllegalArgumentException("Utilizatorul nu a fost gasit."));

        boolean esteProprietar = run.getUtilizator().getUsername().equals(usernameLogat);
        boolean esteModerator  = logat.esteModerator();

        if (!esteProprietar && !esteModerator) {
            throw new SecurityException("Nu aveti permisiunea de a sterge acest run.");
        }

        runRepository.delete(run);
    }

    //  Helpers

    @Transactional(readOnly = true)
    public Run gasesteById(Long id) {
        return runRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Run-ul cu ID=" + id + " nu exista."));
    }

    @Transactional(readOnly = true)
    public List<Run> runuriNeaprobate() {
        return runRepository.findByVerificatFalseOrderByCreatLaDesc();
    }

    @Transactional(readOnly = true)
    public long numaraRunuriUtilizator(String username) {
        Utilizator utilizator = utilizatorRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Utilizatorul nu a fost gasit."));
        return runRepository.countByUtilizatorAndVerificatTrue(utilizator);
    }

    @Transactional(readOnly = true)
    public List<Run> cautaRunuriDupaJoc(String termen) {
        return runRepository.cautaDupaJoc(termen);
    }
}
