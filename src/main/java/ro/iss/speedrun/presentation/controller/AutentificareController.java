package ro.iss.speedrun.presentation.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ro.iss.speedrun.presentation.dto.InregistrareDto;
import ro.iss.speedrun.service.UtilizatorService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * Strat: Presentation (Controller).
 * UC1 – Inregistrare cont nou.
 * Login-ul este gestionat automat de Spring Security.
 */
@Controller
@RequiredArgsConstructor
public class AutentificareController {

    private final UtilizatorService utilizatorService;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("dto", new InregistrareDto());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("dto") InregistrareDto dto,
                           BindingResult errors,
                           RedirectAttributes redirectAttributes) {
        if (!dto.paroleleCoincid()) {
            errors.rejectValue("confirmaParola", "mismatch", "Parolele nu coincid.");
        }

        if (errors.hasErrors()) {
            return "register";
        }

        try {
            utilizatorService.inregistreaza(dto);
            redirectAttributes.addFlashAttribute("succes",
                    "Cont creat cu succes! Te poti autentifica.");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            errors.rejectValue("username", "duplicate", e.getMessage());
            return "register";
        }
    }

    @GetMapping("/genhash")
    @ResponseBody
    public String genHash() {
        return new BCryptPasswordEncoder(12).encode("password");
    }
}
