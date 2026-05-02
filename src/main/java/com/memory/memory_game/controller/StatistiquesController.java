package com.memory.memory_game.controller;

import com.memory.memory_game.model.Joueur;
import com.memory.memory_game.service.JoueurService;
import com.memory.memory_game.service.StatistiquesService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Optional;

@Controller
public class StatistiquesController {

    private final JoueurService joueurService;
    private final StatistiquesService statistiquesService;

    public StatistiquesController(JoueurService joueurService,
                                  StatistiquesService statistiquesService) {
        this.joueurService = joueurService;
        this.statistiquesService = statistiquesService;
    }

    @GetMapping("/statistiques")
    public String afficherStatistiques(HttpSession session, Model model) {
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
        StatistiquesService.Statistiques stats = statistiquesService.obtenirStatistiques(joueur);

        model.addAttribute("joueur", joueur);
        model.addAttribute("stats", stats);

        return "statistiques";
    }
}