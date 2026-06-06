package ro.iss.speedrun.presentation.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ro.iss.speedrun.domain.Utilizator;
import ro.iss.speedrun.presentation.dto.ProfilDto;
import ro.iss.speedrun.service.RunService;
import ro.iss.speedrun.service.UtilizatorService;

import java.io.IOException;

/**
 * Strat: Presentation (Controller).
 * UC2 – Vizualizare si editare profil.
 * UC3 – Upload avatar.
 */
@Controller
@RequestMapping("/profil")
@RequiredArgsConstructor
public class ProfilController {

    private final UtilizatorService utilizatorService;
    private final RunService runService;

    @Value("${app.upload.dir}")
    private String uploadDir;

    @GetMapping
    public String profil(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Utilizator u = utilizatorService.gasesteByUsername(userDetails.getUsername())
                .orElseThrow();
        model.addAttribute("utilizator", u);
        model.addAttribute("runs", runService.runuriUtilizator(userDetails.getUsername()));
        model.addAttribute("dto", toProfilDto(u));
        return "profil";
    }

    @PostMapping("/editeaza")
    public String editeazaProfil(@AuthenticationPrincipal UserDetails userDetails,
                                  @Valid @ModelAttribute("dto") ProfilDto dto,
                                  BindingResult errors,
                                  RedirectAttributes redirectAttributes,
                                  Model model) {
        if (errors.hasErrors()) {
            Utilizator u = utilizatorService.gasesteByUsername(userDetails.getUsername()).orElseThrow();
            model.addAttribute("utilizator", u);
            model.addAttribute("runs", runService.runuriUtilizator(userDetails.getUsername()));
            return "profil";
        }

        try {
            Utilizator u = utilizatorService.gasesteByUsername(userDetails.getUsername()).orElseThrow();
            utilizatorService.actualizeazaProfil(u.getId(), dto);
            redirectAttributes.addFlashAttribute("succes", "Profil actualizat cu succes!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("eroare", e.getMessage());
        }
        return "redirect:/profil";
    }

    @PostMapping("/avatar")
    public String uploadAvatar(@AuthenticationPrincipal UserDetails userDetails,
                                @RequestParam("avatar") MultipartFile fisier,
                                RedirectAttributes redirectAttributes) {
        try {
            Utilizator u = utilizatorService.gasesteByUsername(userDetails.getUsername()).orElseThrow();
            utilizatorService.salveazaAvatar(u.getId(), fisier, uploadDir);
            redirectAttributes.addFlashAttribute("succes", "Avatar incarcat cu succes!");
        } catch (IllegalArgumentException | IOException e) {
            redirectAttributes.addFlashAttribute("eroare", e.getMessage());
        }
        return "redirect:/profil";
    }

    @PostMapping("/avatar/sterge")
    public String stergeAvatar(@AuthenticationPrincipal UserDetails userDetails,
                                RedirectAttributes redirectAttributes) {
        Utilizator u = utilizatorService.gasesteByUsername(userDetails.getUsername()).orElseThrow();
        utilizatorService.stergeAvatar(u.getId());
        redirectAttributes.addFlashAttribute("succes", "Avatar sters.");
        return "redirect:/profil";
    }

    private ProfilDto toProfilDto(Utilizator u) {
        ProfilDto dto = new ProfilDto();
        dto.setEmail(u.getEmail());
        dto.setTara(u.getTara());
        return dto;
    }
}
