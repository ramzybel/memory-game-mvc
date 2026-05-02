package com.memory.memory_game.controller;

import com.memory.memory_game.model.Badge;
import com.memory.memory_game.model.BadgeType;
import com.memory.memory_game.model.Joueur;
import com.memory.memory_game.service.BadgeService;
import com.memory.memory_game.service.JoueurService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
public class BadgeController {

    private final JoueurService joueurService;
    private final BadgeService badgeService;

    public BadgeController(JoueurService joueurService, BadgeService badgeService) {
        this.joueurService = joueurService;
        this.badgeService = badgeService;
    }

    @GetMapping("/badges")
    public String afficherBadges(HttpSession session, Model model) {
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
        List<Badge> badgesDebloques = badgeService.obtenirBadges(joueur);

        List<BadgeInfo> tousLesBadges = new ArrayList<>();
        for (BadgeType type : BadgeType.values()) {
            Badge badge = badgesDebloques.stream()
                    .filter(b -> b.getType() == type)
                    .findFirst()
                    .orElse(null);
            tousLesBadges.add(new BadgeInfo(type, badge != null, badge != null ? badge.getDateDeblocage() : null));
        }

        model.addAttribute("joueur", joueur);
        model.addAttribute("badges", tousLesBadges);
        model.addAttribute("nombreDebloques", badgesDebloques.size());
        model.addAttribute("nombreTotal", BadgeType.values().length);

        return "badges";
    }

    public static class BadgeInfo {
        private final BadgeType type;
        private final boolean debloque;
        private final java.time.LocalDateTime dateDeblocage;

        public BadgeInfo(BadgeType type, boolean debloque, java.time.LocalDateTime dateDeblocage) {
            this.type = type;
            this.debloque = debloque;
            this.dateDeblocage = dateDeblocage;
        }

        public BadgeType getType() { return type; }
        public boolean isDebloque() { return debloque; }
        public java.time.LocalDateTime getDateDeblocage() { return dateDeblocage; }
    }
}