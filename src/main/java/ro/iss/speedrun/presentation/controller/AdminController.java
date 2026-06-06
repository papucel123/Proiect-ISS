package ro.iss.speedrun.presentation.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ro.iss.speedrun.domain.Rol;
import ro.iss.speedrun.service.RunService;
import ro.iss.speedrun.service.UtilizatorService;

/**
 * Strat: Presentation (Controller).
 * Panou de administrare – acces restricționat la MODERATOR si ADMIN.
 * UC4  – Administrare utilizatori.
 * UC6  – Verificare run-uri.
 */
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('MODERATOR','ADMIN')")
public class AdminController {

    private final RunService runService;
    private final UtilizatorService utilizatorService;

    /** Dashboard admin */
    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("runuriNeaprobate", runService.runuriNeaprobate());
        model.addAttribute("totalJucatori",   utilizatorService.numaraUtilizatoriDupaRol(Rol.JUCATOR));
        model.addAttribute("totalModerators", utilizatorService.numaraUtilizatoriDupaRol(Rol.MODERATOR));
        return "admin/dashboard";
    }

    /** UC6: Aprobare run */
    @PostMapping("/runs/{id}/aproba")
    public String aprobaRun(@PathVariable Long id, RedirectAttributes ra) {
        runService.aprobRun(id);
        ra.addFlashAttribute("succes", "Run aprobat!");
        return "redirect:/admin";
    }

    /** UC6: Respingere run */
    @PostMapping("/runs/{id}/respinge")
    public String respingeRun(@PathVariable Long id, RedirectAttributes ra) {
        runService.respingeRun(id);
        ra.addFlashAttribute("succes", "Run respins si sters.");
        return "redirect:/admin";
    }

    /** UC4: Lista utilizatori */
    @GetMapping("/utilizatori")
    @PreAuthorize("hasRole('ADMIN')")
    public String listaUtilizatori(@RequestParam(required = false) String cauta, Model model) {
        if (cauta != null && !cauta.isBlank()) {
            model.addAttribute("utilizatori", utilizatorService.cautaUtilizatori(cauta));
            model.addAttribute("cauta", cauta);
        } else {
            model.addAttribute("utilizatori", utilizatorService.totiUtilizatorii());
        }
        model.addAttribute("roluri", Rol.values());
        return "admin/utilizatori";
    }

    /** UC4: Schimba rolul unui utilizator */
    @PostMapping("/utilizatori/{id}/rol")
    @PreAuthorize("hasRole('ADMIN')")
    public String schimbaRol(@PathVariable Long id,
                              @RequestParam Rol rol,
                              RedirectAttributes ra) {
        utilizatorService.schimbaRol(id, rol);
        ra.addFlashAttribute("succes", "Rol actualizat!");
        return "redirect:/admin/utilizatori";
    }

    /** UC4: Sterge utilizator */
    @PostMapping("/utilizatori/{id}/sterge")
    @PreAuthorize("hasRole('ADMIN')")
    public String stergeUtilizator(@PathVariable Long id, RedirectAttributes ra) {
        utilizatorService.stergeUtilizator(id);
        ra.addFlashAttribute("succes", "Utilizator sters.");
        return "redirect:/admin/utilizatori";
    }
}
