package com.memory.memory_game.controller;

import com.memory.memory_game.model.Joueur;
import com.memory.memory_game.service.AmitieService;
import com.memory.memory_game.service.JoueurService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.Optional;

@Controller
public class ScoreController {

    private final JoueurService joueurService;
    private final AmitieService amitieService;

    public ScoreController(JoueurService joueurService, AmitieService amitieService) {
        this.joueurService = joueurService;
        this.amitieService = amitieService;
    }

    @GetMapping("/scores")
    public String afficherScores(HttpSession session, Model model) {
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
        List<Joueur> classementGlobal = joueurService.obtenirClassement();
        List<Joueur> classementAmis = amitieService.obtenirClassementAmis(joueur);

        model.addAttribute("joueur", joueur);
        model.addAttribute("classement", classementGlobal);
        model.addAttribute("classementAmis", classementAmis);

        return "scores";
    }
}