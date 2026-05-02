package com.memory.memory_game.controller;

import com.memory.memory_game.model.BadgeType;
import com.memory.memory_game.model.Joueur;
import com.memory.memory_game.model.Niveaux;
import com.memory.memory_game.model.Partie;
import com.memory.memory_game.model.StatutPartie;
import com.memory.memory_game.repository.PartieRepository;
import com.memory.memory_game.service.JeuService;
import com.memory.memory_game.service.JoueurService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
public class JeuController {

    private final JeuService jeuService;
    private final JoueurService joueurService;
    private final PartieRepository partieRepository;

    public JeuController(JeuService jeuService,
                         JoueurService joueurService,
                         PartieRepository partieRepository) {
        this.jeuService = jeuService;
        this.joueurService = joueurService;
        this.partieRepository = partieRepository;
    }

    @PostMapping("/jeu/nouvelle")
    public String nouvellePartie(@RequestParam int numero,
                                 @RequestParam(defaultValue = "false") boolean entrainement,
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

        Joueur joueur = joueurOpt.get();

        if (numero < 1 || numero > Niveaux.NOMBRE_NIVEAUX) {
            return "redirect:/accueil";
        }
        if (!entrainement && !Niveaux.estDebloque(numero, joueur.getNumeroMaxAtteint())) {
            return "redirect:/accueil";
        }

        Partie partie = jeuService.creerPartie(joueur, numero, entrainement);
        return "redirect:/jeu/" + partie.getId();
    }

    @GetMapping("/jeu/{id}")
    public String afficherPartie(@PathVariable Long id, HttpSession session, Model model) {
        Long joueurId = (Long) session.getAttribute("joueurId");
        if (joueurId == null) {
            return "redirect:/connexion";
        }

        Optional<Partie> partieOpt = partieRepository.findById(id);
        if (partieOpt.isEmpty()) {
            return "redirect:/accueil";
        }

        Partie partie = partieOpt.get();
        if (!partie.getJoueur().getId().equals(joueurId)) {
            return "redirect:/accueil";
        }

        if (partie.getStatut() == StatutPartie.TERMINEE) {
            model.addAttribute("joueur", partie.getJoueur());
            model.addAttribute("partie", partie);
            model.addAttribute("messagePerformance", getMessagePerformance(partie));
            recupererBadgesFlash(session, model);
            return "victoire";
        }

        if (partie.getStatut() == StatutPartie.ABANDONNEE) {
            return preparerGameOver(partie, session, model);
        }

        if (!partie.isModeEntrainement() && jeuService.estTempsEcoule(partie)) {
            partie.setStatut(StatutPartie.ABANDONNEE);
            partieRepository.save(partie);
            return preparerGameOver(partie, session, model);
        }

        Integer aideActive = (Integer) session.getAttribute("aideActive");
        if (aideActive != null) {
            model.addAttribute("aideActive", aideActive);
            session.removeAttribute("aideActive");
        }

        String aideErreur = (String) session.getAttribute("aideErreur");
        if (aideErreur != null) {
            model.addAttribute("aideErreur", aideErreur);
            session.removeAttribute("aideErreur");
        }

        model.addAttribute("aidesRestantes", 3 - partie.getAidesUtilisees());
        model.addAttribute("creditsJoueur", partie.getJoueur().getCredits());

        if (partie.getStatut() == StatutPartie.EN_COURS && partie.isModeEntrainement()
                && partie.getDateDebutJeu() == null) {
            boolean cartesVisibles = partie.getCartes().stream()
                    .anyMatch(c -> c.isEstRetournee() && !c.isEstTrouvee());
            if (cartesVisibles) {
                jeuService.cacherCartesErronees(partie);
                partie.setDateDebutJeu(java.time.LocalDateTime.now());
                partieRepository.save(partie);
                return "redirect:/jeu/" + id;
            }
        }

        int pairesTotales = partie.getCartes().size() / 2;
        int pairesTrouvees = (int) partie.getCartes().stream().filter(c -> c.isEstTrouvee()).count() / 2;

        model.addAttribute("joueur", partie.getJoueur());
        model.addAttribute("partie", partie);
        model.addAttribute("difficulte", Niveaux.getDifficulte(partie.getNumero()));
        model.addAttribute("erreursMax", Niveaux.getErreursMax(partie.getNumero()));
        model.addAttribute("tempsRestant", jeuService.getTempsRestant(partie));
        model.addAttribute("dureeMemorisation", Niveaux.getDureeMemorisation(partie.getNumero()));
        model.addAttribute("pairesTotales", pairesTotales);
        model.addAttribute("pairesTrouvees", pairesTrouvees);
        model.addAttribute("nombreColonnes", Niveaux.getNombreColonnes(partie.getNumero()));
        model.addAttribute("enMemorisation", partie.getStatut() == StatutPartie.EN_MEMORISATION);

        return "jeu";
    }

    @PostMapping("/jeu/demarrer")
    public String demarrerJeu(@RequestParam Long partieId, HttpSession session) {
        Long joueurId = (Long) session.getAttribute("joueurId");
        if (joueurId == null) {
            return "redirect:/connexion";
        }

        Optional<Partie> partieOpt = partieRepository.findById(partieId);
        if (partieOpt.isEmpty() || !partieOpt.get().getJoueur().getId().equals(joueurId)) {
            return "redirect:/accueil";
        }

        jeuService.demarrerJeu(partieOpt.get());
        return "redirect:/jeu/" + partieId;
    }

    @PostMapping("/jeu/retourner")
    public String retournerCarte(@RequestParam Long partieId,
                                 @RequestParam Long carteId,
                                 HttpSession session) {
        Long joueurId = (Long) session.getAttribute("joueurId");
        if (joueurId == null) {
            return "redirect:/connexion";
        }

        Optional<Partie> partieOpt = partieRepository.findById(partieId);
        if (partieOpt.isEmpty()) {
            return "redirect:/accueil";
        }

        Partie partie = partieOpt.get();
        if (!partie.getJoueur().getId().equals(joueurId)) {
            return "redirect:/accueil";
        }

        JeuService.ResultatRetour resultat = jeuService.retournerCarte(partie, carteId);

        if (!resultat.getBadgesDebloques().isEmpty()) {
            session.setAttribute("badgesFlash", resultat.getBadgesDebloques());
        }

        return "redirect:/jeu/" + partieId;
    }

    @PostMapping("/jeu/abandonner")
    public String abandonnerPartie(@RequestParam Long partieId, HttpSession session) {
        Long joueurId = (Long) session.getAttribute("joueurId");
        if (joueurId == null) {
            return "redirect:/connexion";
        }

        Optional<Partie> partieOpt = partieRepository.findById(partieId);
        if (partieOpt.isEmpty() || !partieOpt.get().getJoueur().getId().equals(joueurId)) {
            return "redirect:/accueil";
        }

        jeuService.abandonner(partieOpt.get());
        return "redirect:/jeu/" + partieId;
    }

    private String preparerGameOver(Partie partie, HttpSession session, Model model) {
        int pairesTotales = partie.getCartes().size() / 2;
        int pairesTrouvees = (int) partie.getCartes().stream().filter(c -> c.isEstTrouvee()).count() / 2;
        int erreursMax = Niveaux.getErreursMax(partie.getNumero());

        String cause;
        if (partie.getErreurs() >= erreursMax) {
            cause = "erreurs";
        } else if (!partie.isModeEntrainement() && partie.getDateDebutJeu() != null
                && jeuService.getTempsRestant(partie) == 0) {
            cause = "temps";
        } else {
            cause = "abandon";
        }

        model.addAttribute("joueur", partie.getJoueur());
        model.addAttribute("partie", partie);
        model.addAttribute("cause", cause);
        model.addAttribute("pairesTotales", pairesTotales);
        model.addAttribute("pairesTrouvees", pairesTrouvees);

        recupererBadgesFlash(session, model);

        return "game-over";
    }

    @SuppressWarnings("unchecked")
    private void recupererBadgesFlash(HttpSession session, Model model) {
        List<BadgeType> badgesFlash = (List<BadgeType>) session.getAttribute("badgesFlash");
        if (badgesFlash != null && !badgesFlash.isEmpty()) {
            model.addAttribute("badgesDebloques", badgesFlash);
            session.removeAttribute("badgesFlash");
        } else {
            model.addAttribute("badgesDebloques", new ArrayList<BadgeType>());
        }
    }

    private String getMessagePerformance(Partie partie) {
        int erreurs = partie.getErreurs();
        if (erreurs == 0) return "Performance parfaite !";
        if (erreurs <= 3) return "Excellent !";
        if (erreurs <= 6) return "Bien joue !";
        return "Tu t'ameliores a chaque partie";
    }

    @PostMapping("/jeu/aide")
    public String utiliserAide(@RequestParam Long partieId,
                               @RequestParam int duree,
                               HttpSession session,
                               Model model) {
        Long joueurId = (Long) session.getAttribute("joueurId");
        if (joueurId == null) {
            return "redirect:/connexion";
        }

        Optional<Partie> partieOpt = partieRepository.findById(partieId);
        if (partieOpt.isEmpty() || !partieOpt.get().getJoueur().getId().equals(joueurId)) {
            return "redirect:/accueil";
        }

        int cout;
        if (duree == 1) cout = 5;
        else if (duree == 2) cout = 7;
        else if (duree == 3) cout = 10;
        else return "redirect:/jeu/" + partieId;

        try {
            jeuService.utiliserAide(partieOpt.get(), cout);
            session.setAttribute("aideActive", duree);
        } catch (IllegalArgumentException e) {
            session.setAttribute("aideErreur", e.getMessage());
        }

        return "redirect:/jeu/" + partieId;
    }

    @PostMapping("/jeu/cacher-erronees")
    public String cacherErronees(@RequestParam Long partieId, HttpSession session) {
        Long joueurId = (Long) session.getAttribute("joueurId");
        if (joueurId == null) {
            return "redirect:/connexion";
        }

        Optional<Partie> partieOpt = partieRepository.findById(partieId);
        if (partieOpt.isEmpty() || !partieOpt.get().getJoueur().getId().equals(joueurId)) {
            return "redirect:/accueil";
        }

        jeuService.cacherCartesErronees(partieOpt.get());
        return "redirect:/jeu/" + partieId;
    }
}