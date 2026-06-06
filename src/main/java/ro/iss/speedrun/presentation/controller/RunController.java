package ro.iss.speedrun.presentation.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ro.iss.speedrun.domain.Run;
import ro.iss.speedrun.presentation.dto.RunDto;
import ro.iss.speedrun.service.RunService;

/**
 * Strat: Presentation (Controller).
 * UC5 – Trimitere run nou.
 * UC8 – Vizualizare run-uri proprii.
 * UC9 – Editare run.
 * UC10 – Stergere run.
 */
@Controller
@RequestMapping("/runs")
@RequiredArgsConstructor
public class RunController {

    private final RunService runService;

    /** UC5: Formular trimitere run */
    @GetMapping("/nou")
    public String formularRun(Model model,
                               @AuthenticationPrincipal UserDetails userDetails) {
        model.addAttribute("dto", new RunDto());
        model.addAttribute("joculriExistente", runService.joculriDisponibile());
        return "run-form";
    }

    @PostMapping("/nou")
    public String trimiteRun(@Valid @ModelAttribute("dto") RunDto dto,
                              BindingResult errors,
                              @AuthenticationPrincipal UserDetails userDetails,
                              RedirectAttributes redirectAttributes,
                              Model model) {
        if (errors.hasErrors()) {
            model.addAttribute("joculriExistente", runService.joculriDisponibile());
            return "run-form";
        }

        try {
            runService.trimiteRun(dto, userDetails.getUsername());
            redirectAttributes.addFlashAttribute("succes",
                    "Run trimis cu succes! Asteapta verificarea de catre un moderator.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("eroare", e.getMessage());
        }
        return "redirect:/profil";
    }

    /** UC9: Formular editare run */
    @GetMapping("/{id}/editeaza")
    public String formularEditare(@PathVariable Long id, Model model,
                                   @AuthenticationPrincipal UserDetails userDetails) {
        Run run = runService.gasesteById(id);
        RunDto dto = new RunDto();
        dto.setJoc(run.getJoc());
        dto.setCategorie(run.getCategorie());
        dto.setTimpSecunde(run.getTimpSecunde());
        dto.setPlatforma(run.getPlatforma());
        dto.setLinkVideo(run.getLinkVideo());
        dto.setObservatii(run.getObservatii());

        model.addAttribute("dto", dto);
        model.addAttribute("runId", id);
        model.addAttribute("joculriExistente", runService.joculriDisponibile());
        return "run-form";
    }

    @PostMapping("/{id}/editeaza")
    public String editeazaRun(@PathVariable Long id,
                               @Valid @ModelAttribute("dto") RunDto dto,
                               BindingResult errors,
                               @AuthenticationPrincipal UserDetails userDetails,
                               RedirectAttributes redirectAttributes,
                               Model model) {
        if (errors.hasErrors()) {
            model.addAttribute("runId", id);
            model.addAttribute("joculriExistente", runService.joculriDisponibile());
            return "run-form";
        }

        try {
            runService.actualizeazaRun(id, dto, userDetails.getUsername());
            redirectAttributes.addFlashAttribute("succes", "Run actualizat cu succes!");
        } catch (SecurityException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("eroare", e.getMessage());
        }
        return "redirect:/profil";
    }

    /** UC10: Stergere run */
    @PostMapping("/{id}/sterge")
    public String stergeRun(@PathVariable Long id,
                             @AuthenticationPrincipal UserDetails userDetails,
                             RedirectAttributes redirectAttributes) {
        try {
            runService.stergeRun(id, userDetails.getUsername());
            redirectAttributes.addFlashAttribute("succes", "Run sters.");
        } catch (SecurityException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("eroare", e.getMessage());
        }
        return "redirect:/profil";
    }
}
