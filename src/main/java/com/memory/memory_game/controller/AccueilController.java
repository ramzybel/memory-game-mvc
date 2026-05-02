package com.memory.memory_game.controller;

import com.memory.memory_game.model.Joueur;
import com.memory.memory_game.model.Niveaux;
import com.memory.memory_game.model.Partie;
import com.memory.memory_game.model.StatutPartie;
import com.memory.memory_game.repository.PartieRepository;
import com.memory.memory_game.service.JoueurService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
public class AccueilController {

    private final JoueurService joueurService;
    private final PartieRepository partieRepository;

    public AccueilController(JoueurService joueurService,
                             PartieRepository partieRepository) {
        this.joueurService = joueurService;
        this.partieRepository = partieRepository;
    }

    @GetMapping("/accueil")
    public String afficherAccueil(
            @RequestParam(required = false) Integer challengeSelect,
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

        List<NiveauInfo> niveaux = new ArrayList<>();
        for (int i = 1; i <= Niveaux.NOMBRE_NIVEAUX; i++) {
            NiveauInfo info = new NiveauInfo(
                    i,
                    Niveaux.getDifficulte(i),
                    Niveaux.getNombrePaires(i) * 2,
                    Niveaux.getTempsMax(i),
                    Niveaux.getErreursMax(i),
                    Niveaux.getCoefficient(i),
                    Niveaux.estDebloque(i, joueur.getNumeroMaxAtteint())
            );
            niveaux.add(info);
        }

        int niveauSelectionne;
        if (challengeSelect != null && challengeSelect >= 1 && challengeSelect <= Niveaux.NOMBRE_NIVEAUX
                && Niveaux.estDebloque(challengeSelect, joueur.getNumeroMaxAtteint())) {
            niveauSelectionne = challengeSelect;
        } else {
            niveauSelectionne = Math.min(joueur.getNumeroMaxAtteint() + 1, Niveaux.NOMBRE_NIVEAUX);
        }

        NiveauInfo niveauChallengeInfo = niveaux.get(niveauSelectionne - 1);

        List<Partie> partiesEntrainement = partieRepository.findByJoueurAndModeEntrainementAndStatut(
                joueur, true, StatutPartie.EN_COURS);

        model.addAttribute("joueur", joueur);
        model.addAttribute("niveaux", niveaux);
        model.addAttribute("niveauChallengeSelectionne", niveauSelectionne);
        model.addAttribute("niveauChallengeInfo", niveauChallengeInfo);
        model.addAttribute("nombrePartiesEnCours", partiesEntrainement.size());

        return "accueil";
    }

    @GetMapping("/sauvegardes")
    public String afficherSauvegardes(HttpSession session, Model model) {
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
        List<Partie> parties = partieRepository.findByJoueurAndModeEntrainementAndStatut(
                joueur, true, StatutPartie.EN_COURS);

        model.addAttribute("joueur", joueur);
        model.addAttribute("sauvegardes", parties);

        return "sauvegardes";
    }

    public static class NiveauInfo {
        private final int numero;
        private final String difficulte;
        private final int nombreCartes;
        private final int tempsMax;
        private final int erreursMax;
        private final int coefficient;
        private final boolean debloque;

        public NiveauInfo(int numero, String difficulte, int nombreCartes,
                          int tempsMax, int erreursMax, int coefficient, boolean debloque) {
            this.numero = numero;
            this.difficulte = difficulte;
            this.nombreCartes = nombreCartes;
            this.tempsMax = tempsMax;
            this.erreursMax = erreursMax;
            this.coefficient = coefficient;
            this.debloque = debloque;
        }

        public int getNumero() { return numero; }
        public String getDifficulte() { return difficulte; }
        public int getNombreCartes() { return nombreCartes; }
        public int getTempsMax() { return tempsMax; }
        public int getErreursMax() { return erreursMax; }
        public int getCoefficient() { return coefficient; }
        public boolean isDebloque() { return debloque; }
    }
}