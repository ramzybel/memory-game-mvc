package com.memory.memory_game.controller;

import com.memory.memory_game.model.Amitie;
import com.memory.memory_game.model.Joueur;
import com.memory.memory_game.service.AmitieService;
import com.memory.memory_game.service.JoueurService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Optional;

@Controller
public class AmitieController {

    private final JoueurService joueurService;
    private final AmitieService amitieService;

    public AmitieController(JoueurService joueurService, AmitieService amitieService) {
        this.joueurService = joueurService;
        this.amitieService = amitieService;
    }

    @GetMapping("/amis")
    public String afficherAmis(@RequestParam(required = false) String recherche,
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

        List<Amitie> amis = amitieService.obtenirAmis(joueur);
        List<Amitie> demandesRecues = amitieService.obtenirDemandesRecues(joueur);
        List<Amitie> demandesEnvoyees = amitieService.obtenirDemandesEnvoyees(joueur);

        List<Joueur> resultatsRecherche = recherche != null
                ? amitieService.rechercherJoueurs(recherche, joueur)
                : List.of();

        String erreur = (String) session.getAttribute("erreurAmis");
        if (erreur != null) {
            model.addAttribute("erreur", erreur);
            session.removeAttribute("erreurAmis");
        }

        model.addAttribute("joueur", joueur);
        model.addAttribute("amis", amis);
        model.addAttribute("demandesRecues", demandesRecues);
        model.addAttribute("demandesEnvoyees", demandesEnvoyees);
        model.addAttribute("resultatsRecherche", resultatsRecherche);
        model.addAttribute("rechercheActive", recherche);

        return "amis";
    }

    @PostMapping("/amis/envoyer")
    public String envoyerDemande(@RequestParam String nomCible,
                                 HttpSession session, Model model) {
        Long joueurId = (Long) session.getAttribute("joueurId");
        if (joueurId == null) {
            return "redirect:/connexion";
        }

        Optional<Joueur> joueurOpt = joueurService.trouverParId(joueurId);
        if (joueurOpt.isEmpty()) {
            return "redirect:/connexion";
        }

        try {
            amitieService.envoyerDemande(joueurOpt.get(), nomCible);
            return "redirect:/amis?success=envoyee";
        } catch (IllegalArgumentException e) {
            session.setAttribute("erreurAmis", e.getMessage());
            return "redirect:/amis";
        }
    }

    @PostMapping("/amis/accepter")
    public String accepter(@RequestParam Long amitieId, HttpSession session) {
        Long joueurId = (Long) session.getAttribute("joueurId");
        if (joueurId == null) {
            return "redirect:/connexion";
        }

        Optional<Joueur> joueurOpt = joueurService.trouverParId(joueurId);
        if (joueurOpt.isEmpty()) {
            return "redirect:/connexion";
        }

        try {
            amitieService.accepterDemande(joueurOpt.get(), amitieId);
            return "redirect:/amis?success=acceptee";
        } catch (IllegalArgumentException e) {
            return "redirect:/amis";
        }
    }

    @PostMapping("/amis/refuser")
    public String refuser(@RequestParam Long amitieId, HttpSession session) {
        Long joueurId = (Long) session.getAttribute("joueurId");
        if (joueurId == null) {
            return "redirect:/connexion";
        }

        Optional<Joueur> joueurOpt = joueurService.trouverParId(joueurId);
        if (joueurOpt.isEmpty()) {
            return "redirect:/connexion";
        }

        try {
            amitieService.refuserDemande(joueurOpt.get(), amitieId);
        } catch (IllegalArgumentException e) {
        }
        return "redirect:/amis";
    }

    @PostMapping("/amis/annuler")
    public String annuler(@RequestParam Long amitieId, HttpSession session) {
        Long joueurId = (Long) session.getAttribute("joueurId");
        if (joueurId == null) {
            return "redirect:/connexion";
        }

        Optional<Joueur> joueurOpt = joueurService.trouverParId(joueurId);
        if (joueurOpt.isEmpty()) {
            return "redirect:/connexion";
        }

        try {
            amitieService.annulerDemande(joueurOpt.get(), amitieId);
        } catch (IllegalArgumentException e) {
        }
        return "redirect:/amis";
    }

    @PostMapping("/amis/supprimer")
    public String supprimer(@RequestParam Long amitieId, HttpSession session) {
        Long joueurId = (Long) session.getAttribute("joueurId");
        if (joueurId == null) {
            return "redirect:/connexion";
        }

        Optional<Joueur> joueurOpt = joueurService.trouverParId(joueurId);
        if (joueurOpt.isEmpty()) {
            return "redirect:/connexion";
        }

        try {
            amitieService.supprimerAmi(joueurOpt.get(), amitieId);
        } catch (IllegalArgumentException e) {
        }
        return "redirect:/amis";
    }
}