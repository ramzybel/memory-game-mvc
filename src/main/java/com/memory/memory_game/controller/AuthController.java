package com.memory.memory_game.controller;

import com.memory.memory_game.model.Joueur;
import com.memory.memory_game.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/")
    public String racine(HttpSession session) {
        if (session.getAttribute("joueurId") != null) {
            return "redirect:/accueil";
        }
        return "redirect:/connexion";
    }

    @GetMapping("/connexion")
    public String afficherConnexion(HttpSession session) {
        if (session.getAttribute("joueurId") != null) {
            return "redirect:/accueil";
        }
        return "connexion";
    }

    @PostMapping("/connexion")
    public String traiterConnexion(@RequestParam String nom,
                                   @RequestParam String motDePasse,
                                   HttpSession session,
                                   Model model) {
        Optional<Joueur> joueurOpt = authService.authentifier(nom, motDePasse);

        if (joueurOpt.isEmpty()) {
            model.addAttribute("erreur", "Nom ou mot de passe incorrect");
            model.addAttribute("nomSaisi", nom);
            return "connexion";
        }

        session.setAttribute("joueurId", joueurOpt.get().getId());
        return "redirect:/accueil";
    }

    @GetMapping("/inscription")
    public String afficherInscription(HttpSession session) {
        if (session.getAttribute("joueurId") != null) {
            return "redirect:/accueil";
        }
        return "inscription";
    }

    @PostMapping("/inscription")
    public String traiterInscription(@RequestParam String nom,
                                     @RequestParam String motDePasse,
                                     @RequestParam String confirmation,
                                     HttpSession session,
                                     Model model) {
        if (!motDePasse.equals(confirmation)) {
            model.addAttribute("erreur", "Les mots de passe ne correspondent pas");
            model.addAttribute("nomSaisi", nom);
            return "inscription";
        }

        try {
            Joueur joueur = authService.inscrire(nom, motDePasse);
            session.setAttribute("joueurId", joueur.getId());
            return "redirect:/accueil";
        } catch (IllegalArgumentException e) {
            model.addAttribute("erreur", e.getMessage());
            model.addAttribute("nomSaisi", nom);
            return "inscription";
        }
    }

    @PostMapping("/deconnexion")
    public String deconnexion(HttpSession session) {
        session.invalidate();
        return "redirect:/connexion";
    }
}