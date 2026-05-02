package com.memory.memory_game.service;

import com.memory.memory_game.model.BadgeType;
import com.memory.memory_game.model.Carte;
import com.memory.memory_game.model.Joueur;
import com.memory.memory_game.model.Niveaux;
import com.memory.memory_game.model.Partie;
import com.memory.memory_game.model.StatutPartie;
import com.memory.memory_game.repository.CarteRepository;
import com.memory.memory_game.repository.PartieRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class JeuService {

    private final PartieRepository partieRepository;
    private final CarteRepository carteRepository;
    private final JoueurService joueurService;
    private final BadgeService badgeService;

    public JeuService(PartieRepository partieRepository,
                      CarteRepository carteRepository,
                      JoueurService joueurService,
                      BadgeService badgeService) {
        this.partieRepository = partieRepository;
        this.carteRepository = carteRepository;
        this.joueurService = joueurService;
        this.badgeService = badgeService;
    }

    public Partie creerPartie(Joueur joueur, int numero, boolean modeEntrainement) {
        abandonnerPartiesEnCours(joueur);

        Partie partie = new Partie(joueur, numero, modeEntrainement);
        int nombrePaires = Niveaux.getNombrePaires(numero);
        List<Carte> cartes = genererGrille(partie, nombrePaires);
        partie.setCartes(cartes);

        for (Carte c : cartes) {
            c.setEstRetournee(true);
        }

        return partieRepository.save(partie);
    }

    private void abandonnerPartiesEnCours(Joueur joueur) {
        List<Partie> enCours = partieRepository.findByJoueurAndStatut(joueur, StatutPartie.EN_COURS);
        List<Partie> enMemorisation = partieRepository.findByJoueurAndStatut(joueur, StatutPartie.EN_MEMORISATION);

        for (Partie p : enCours) {
            if (!p.isModeEntrainement()) {
                p.setStatut(StatutPartie.ABANDONNEE);
                partieRepository.save(p);
            }
        }
        for (Partie p : enMemorisation) {
            p.setStatut(StatutPartie.ABANDONNEE);
            partieRepository.save(p);
        }
    }

    public Partie demarrerJeu(Partie partie) {
        if (partie.getStatut() != StatutPartie.EN_MEMORISATION) {
            return partie;
        }
        for (Carte c : partie.getCartes()) {
            c.setEstRetournee(false);
        }
        partie.setStatut(StatutPartie.EN_COURS);
        partie.setDateDebutJeu(LocalDateTime.now());
        partie.setDateDerniereAction(LocalDateTime.now());
        return partieRepository.save(partie);
    }

    private List<Carte> genererGrille(Partie partie, int nombrePaires) {
        List<Integer> imageIds = new ArrayList<>();
        for (int i = 1; i <= nombrePaires; i++) {
            imageIds.add(i);
            imageIds.add(i);
        }
        Collections.shuffle(imageIds);

        List<Carte> cartes = new ArrayList<>();
        for (int position = 0; position < imageIds.size(); position++) {
            Carte carte = new Carte(partie, position, imageIds.get(position));
            cartes.add(carte);
        }
        return cartes;
    }

    public ResultatRetour retournerCarte(Partie partie, Long carteId) {
        List<BadgeType> badgesDebloques = new ArrayList<>();

        if (partie.getStatut() != StatutPartie.EN_COURS) {
            return new ResultatRetour(partie, badgesDebloques);
        }

        if (!partie.isModeEntrainement() && estTempsEcoule(partie)) {
            partie.setStatut(StatutPartie.ABANDONNEE);
            Partie partieSauvee = partieRepository.save(partie);
            badgesDebloques = badgeService.verifierEtDebloquer(partie.getJoueur(), partieSauvee);
            return new ResultatRetour(partieSauvee, badgesDebloques);
        }

        Carte carte = partie.getCartes().stream()
                .filter(c -> c.getId().equals(carteId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Carte introuvable"));

        if (carte.isEstTrouvee() || carte.isEstRetournee()) {
            return new ResultatRetour(partie, badgesDebloques);
        }

        List<Carte> retournees = partie.getCartes().stream()
                .filter(Carte::isEstRetournee)
                .filter(c -> !c.isEstTrouvee())
                .toList();

        if (retournees.size() >= 2) {
            retournees.forEach(c -> c.setEstRetournee(false));
        }

        carte.setEstRetournee(true);

        List<Carte> maintenantRetournees = partie.getCartes().stream()
                .filter(Carte::isEstRetournee)
                .filter(c -> !c.isEstTrouvee())
                .toList();

        boolean paireErronee = false;
        if (maintenantRetournees.size() == 2) {
            verifierPaire(partie, maintenantRetournees);
            if (!maintenantRetournees.get(0).isEstTrouvee()) {
                paireErronee = true;
            }
        }

        partie.setDateDerniereAction(LocalDateTime.now());

        boolean partieFinie = false;

        if (toutesPairesTrouvees(partie)) {
            terminerPartie(partie);
            partieFinie = true;
        } else if (!partie.isModeEntrainement()
                && partie.getErreurs() >= Niveaux.getErreursMax(partie.getNumero())) {
            partie.setStatut(StatutPartie.ABANDONNEE);
            partieFinie = true;
        }

        Partie partieSauvee = partieRepository.save(partie);

        if (partieFinie) {
            badgesDebloques = badgeService.verifierEtDebloquer(partie.getJoueur(), partieSauvee);
        }

        if (paireErronee && !partieFinie) {
            return new ResultatRetour(partieSauvee, badgesDebloques, true);
        }

        return new ResultatRetour(partieSauvee, badgesDebloques);
    }

    private void verifierPaire(Partie partie, List<Carte> deuxCartes) {
        Carte c1 = deuxCartes.get(0);
        Carte c2 = deuxCartes.get(1);
        if (c1.getImageId() == c2.getImageId()) {
            c1.setEstTrouvee(true);
            c2.setEstTrouvee(true);
        } else {
            partie.setErreurs(partie.getErreurs() + 1);
        }
    }

    private boolean toutesPairesTrouvees(Partie partie) {
        return partie.getCartes().stream().allMatch(Carte::isEstTrouvee);
    }

    public boolean estTempsEcoule(Partie partie) {
        if (partie.isModeEntrainement() || partie.getDateDebutJeu() == null) {
            return false;
        }
        long secondes = Duration.between(partie.getDateDebutJeu(), LocalDateTime.now()).getSeconds();
        return secondes > Niveaux.getTempsMax(partie.getNumero());
    }

    public int getTempsRestant(Partie partie) {
        if (partie.isModeEntrainement() || partie.getDateDebutJeu() == null) {
            return 0;
        }
        long secondesEcoulees = Duration.between(partie.getDateDebutJeu(), LocalDateTime.now()).getSeconds();
        int tempsMax = Niveaux.getTempsMax(partie.getNumero());
        return (int) Math.max(0, tempsMax - secondesEcoulees);
    }

    private void terminerPartie(Partie partie) {
        partie.setStatut(StatutPartie.TERMINEE);
        if (!partie.isModeEntrainement()) {
            int score = calculerScore(partie);
            partie.setScore(score);
            joueurService.ajouterScore(partie.getJoueur(), score);
            joueurService.mettreAJourNumeroMax(partie.getJoueur(), partie.getNumero());
            joueurService.incrementerPartiesGagnees(partie.getJoueur());

            int creditsGagnes = joueurService.getCreditsParVictoire(partie.getNumero());
            joueurService.ajouterCredits(partie.getJoueur(), creditsGagnes);
        }
    }

    public int calculerScore(Partie partie) {
        int pairesTrouvees = (int) partie.getCartes().stream().filter(Carte::isEstTrouvee).count() / 2;
        int coefficient = Niveaux.getCoefficient(partie.getNumero());
        int scoreBrut = (pairesTrouvees * 100) / (partie.getErreurs() + 1) * coefficient;

        int penalite = partie.getAidesUtilisees() * 10;
        int scoreAvecPenalite = scoreBrut * (100 - penalite) / 100;
        return Math.max(0, scoreAvecPenalite);
    }

    public Partie abandonner(Partie partie) {
        partie.setStatut(StatutPartie.ABANDONNEE);
        partie.setDateDerniereAction(LocalDateTime.now());
        Partie partieSauvee = partieRepository.save(partie);
        badgeService.verifierEtDebloquer(partie.getJoueur(), partieSauvee);
        return partieSauvee;
    }

    public Partie cacherCartesErronees(Partie partie) {
        partie.getCartes().stream()
                .filter(Carte::isEstRetournee)
                .filter(c -> !c.isEstTrouvee())
                .forEach(c -> c.setEstRetournee(false));
        return partieRepository.save(partie);
    }

    public static class ResultatRetour {
        private final Partie partie;
        private final List<BadgeType> badgesDebloques;
        private final boolean paireErronee;

        public ResultatRetour(Partie partie, List<BadgeType> badgesDebloques) {
            this(partie, badgesDebloques, false);
        }

        public ResultatRetour(Partie partie, List<BadgeType> badgesDebloques, boolean paireErronee) {
            this.partie = partie;
            this.badgesDebloques = badgesDebloques;
            this.paireErronee = paireErronee;
        }

        public Partie getPartie() { return partie; }
        public List<BadgeType> getBadgesDebloques() { return badgesDebloques; }
        public boolean isPaireErronee() { return paireErronee; }
    }

    public Partie utiliserAide(Partie partie, int cout) {
        if (partie.getStatut() != StatutPartie.EN_COURS) {
            throw new IllegalArgumentException("La partie n'est pas en cours");
        }
        if (partie.getAidesUtilisees() >= 3) {
            throw new IllegalArgumentException("Tu as déjà utilisé 3 aides dans cette partie");
        }

        Joueur joueur = partie.getJoueur();
        joueurService.debiterCredits(joueur, cout);

        partie.setAidesUtilisees(partie.getAidesUtilisees() + 1);
        partie.setCreditsDepenses(partie.getCreditsDepenses() + cout);

        return partieRepository.save(partie);
    }
}