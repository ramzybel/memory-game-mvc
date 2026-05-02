package com.memory.memory_game.controller;

import com.memory.memory_game.model.Joueur;
import com.memory.memory_game.service.AuthService;
import com.memory.memory_game.service.JoueurService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

@Controller
public class ProfilController {

    private final JoueurService joueurService;
    private final AuthService authService;

    public ProfilController(JoueurService joueurService, AuthService authService) {
        this.joueurService = joueurService;
        this.authService = authService;
    }

    @GetMapping("/profil")
    public String afficherProfil(HttpSession session, Model model) {
        Long joueurId = (Long) session.getAttribute("joueurId");
        if (joueurId == null) {
            return "redirect:/connexion";
        }

        Optional<Joueur> joueurOpt = joueurService.trouverParId(joueurId);
        if (joueurOpt.isEmpty()) {
            session.invalidate();
            return "redirect:/connexion";
        }

        model.addAttribute("joueur", joueurOpt.get());
        return "profil";
    }

    @PostMapping("/profil/theme")
    public String changerTheme(@RequestParam String theme, HttpSession session) {
        Long joueurId = (Long) session.getAttribute("joueurId");
        if (joueurId == null) {
            return "redirect:/connexion";
        }

        Optional<Joueur> joueurOpt = joueurService.trouverParId(joueurId);
        if (joueurOpt.isEmpty()) {
            session.invalidate();
            return "redirect:/connexion";
        }

        joueurService.mettreAJourTheme(joueurOpt.get(), theme);
        return "redirect:/profil?success=theme";
    }

    @PostMapping("/profil/avatar")
    public String changerAvatar(@RequestParam(required = false) String avatarEmoji,
                                @RequestParam(required = false) String avatarCouleur,
                                HttpSession session) {
        Long joueurId = (Long) session.getAttribute("joueurId");
        if (joueurId == null) {
            return "redirect:/connexion";
        }

        Optional<Joueur> joueurOpt = joueurService.trouverParId(joueurId);
        if (joueurOpt.isEmpty()) {
            session.invalidate();
            return "redirect:/connexion";
        }

        joueurService.mettreAJourAvatar(joueurOpt.get(), avatarEmoji, avatarCouleur);
        return "redirect:/profil?success=avatar";
    }

    @PostMapping("/profil/motdepasse")
    public String changerMotDePasse(@RequestParam String motDePasseActuel,
                                    @RequestParam String nouveauMotDePasse,
                                    @RequestParam String confirmation,
                                    HttpSession session, Model model) {
        Long joueurId = (Long) session.getAttribute("joueurId");
        if (joueurId == null) {
            return "redirect:/connexion";
        }

        Optional<Joueur> joueurOpt = joueurService.trouverParId(joueurId);
        if (joueurOpt.isEmpty()) {
            session.invalidate();
            return "redirect:/connexion";
        }

        Joueur joueur = joueurOpt.get();

        Optional<Joueur> verif = authService.authentifier(joueur.getNom(), motDePasseActuel);
        if (verif.isEmpty()) {
            model.addAttribute("joueur", joueur);
            model.addAttribute("erreurMdp", "Mot de passe actuel incorrect");
            return "profil";
        }

        if (!nouveauMotDePasse.equals(confirmation)) {
            model.addAttribute("joueur", joueur);
            model.addAttribute("erreurMdp", "Les nouveaux mots de passe ne correspondent pas");
            return "profil";
        }

        if (nouveauMotDePasse.length() < 6) {
            model.addAttribute("joueur", joueur);
            model.addAttribute("erreurMdp", "Le mot de passe doit contenir au moins 6 caractères");
            return "profil";
        }

        String nouveauSel = authService.genererSel();
        String nouveauHash = authService.hacher(nouveauMotDePasse, nouveauSel);
        joueurService.changerMotDePasse(joueur, nouveauHash, nouveauSel);

        return "redirect:/profil?success=motdepasse";
    }
}