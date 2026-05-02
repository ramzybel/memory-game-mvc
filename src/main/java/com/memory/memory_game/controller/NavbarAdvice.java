package com.memory.memory_game.controller;

import com.memory.memory_game.model.Joueur;
import com.memory.memory_game.service.AmitieService;
import com.memory.memory_game.service.JoueurService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Optional;

@ControllerAdvice
public class NavbarAdvice {

    private final JoueurService joueurService;
    private final AmitieService amitieService;

    public NavbarAdvice(JoueurService joueurService, AmitieService amitieService) {
        this.joueurService = joueurService;
        this.amitieService = amitieService;
    }

    @ModelAttribute("demandesEnAttente")
    public Long demandesEnAttente(HttpSession session) {
        Long joueurId = (Long) session.getAttribute("joueurId");
        if (joueurId == null) {
            return 0L;
        }
        Optional<Joueur> joueurOpt = joueurService.trouverParId(joueurId);
        if (joueurOpt.isEmpty()) {
            return 0L;
        }
        return amitieService.compterDemandesRecues(joueurOpt.get());
    }
}