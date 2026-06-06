package ro.iss.speedrun.presentation.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ro.iss.speedrun.service.RunService;

/**
 * Strat: Presentation (Controller).
 * UC7 – Vizualizare clasament public.
 */
@Controller
@RequiredArgsConstructor
public class ClasamentController {

    private final RunService runService;

    /** Pagina principala – clasament general */
    @GetMapping("/")
    public String index(Model model,
                        @RequestParam(required = false) String joc,
                        @RequestParam(required = false) String categorie) {
        model.addAttribute("jocuri", runService.joculriDisponibile());

        if (joc != null && !joc.isBlank()) {
            model.addAttribute("jocSelectat", joc);
            model.addAttribute("categorii", runService.categoriiPentruJoc(joc));

            if (categorie != null && !categorie.isBlank()) {
                model.addAttribute("categorieSelectata", categorie);
                model.addAttribute("runs", runService.clasamentPerJocSiCategorie(joc, categorie));
            } else {
                model.addAttribute("runs", runService.clasamentGeneral()
                        .stream().filter(r -> r.getJoc().equals(joc)).toList());
            }
        } else {
            model.addAttribute("runs", runService.clasamentGeneral());
        }

        return "clasament";
    }

    /** Cautare runs dupa joc */
    @GetMapping("/cauta")
    public String cauta(@RequestParam String termen, Model model) {
        model.addAttribute("runs", runService.cautaRunuriDupaJoc(termen));
        model.addAttribute("termen", termen);
        model.addAttribute("jocuri", runService.joculriDisponibile());
        return "clasament";
    }
}
