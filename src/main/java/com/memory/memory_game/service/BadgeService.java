package com.memory.memory_game.service;

import com.memory.memory_game.model.Badge;
import com.memory.memory_game.model.BadgeType;
import com.memory.memory_game.model.Carte;
import com.memory.memory_game.model.Joueur;
import com.memory.memory_game.model.Niveaux;
import com.memory.memory_game.model.Partie;
import com.memory.memory_game.model.StatutPartie;
import com.memory.memory_game.repository.BadgeRepository;
import com.memory.memory_game.repository.PartieRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Service
public class BadgeService {

    private final BadgeRepository badgeRepository;
    private final PartieRepository partieRepository;

    public BadgeService(BadgeRepository badgeRepository, PartieRepository partieRepository) {
        this.badgeRepository = badgeRepository;
        this.partieRepository = partieRepository;
    }

    public List<Badge> obtenirBadges(Joueur joueur) {
        return badgeRepository.findByJoueurOrderByDateDeblocageDesc(joueur);
    }

    public boolean possedeBadge(Joueur joueur, BadgeType type) {
        return badgeRepository.existsByJoueurAndType(joueur, type);
    }

    public List<BadgeType> verifierEtDebloquer(Joueur joueur, Partie partieTerminee) {
        List<BadgeType> nouveauxBadges = new ArrayList<>();

        if (partieTerminee.isModeEntrainement()) {
            verifierPerseverant(joueur, nouveauxBadges);
            return persister(joueur, nouveauxBadges);
        }

        boolean estVictoire = partieTerminee.getStatut() == StatutPartie.TERMINEE;

        if (estVictoire) {
            verifierPremiereVictoire(joueur, nouveauxBadges);
            verifierPerformanceParfaite(joueur, partieTerminee, nouveauxBadges);
            verifierVitesseEclair(joueur, partieTerminee, nouveauxBadges);
            verifierSerieDeTrois(joueur, nouveauxBadges);
            verifierCompletionniste(joueur, nouveauxBadges);
        }

        verifierPerseverant(joueur, nouveauxBadges);

        return persister(joueur, nouveauxBadges);
    }

    private void verifierPremiereVictoire(Joueur joueur, List<BadgeType> nouveauxBadges) {
        if (!possedeBadge(joueur, BadgeType.PREMIERE_VICTOIRE)) {
            nouveauxBadges.add(BadgeType.PREMIERE_VICTOIRE);
        }
    }

    private void verifierPerformanceParfaite(Joueur joueur, Partie partie, List<BadgeType> nouveauxBadges) {
        if (partie.getErreurs() == 0 && !possedeBadge(joueur, BadgeType.PERFORMANCE_PARFAITE)) {
            nouveauxBadges.add(BadgeType.PERFORMANCE_PARFAITE);
        }
    }

    private void verifierVitesseEclair(Joueur joueur, Partie partie, List<BadgeType> nouveauxBadges) {
        if (partie.getNumero() > 2) return;
        if (possedeBadge(joueur, BadgeType.VITESSE_ECLAIR)) return;
        if (partie.getDateDebutJeu() == null) return;

        long secondes = Duration.between(partie.getDateDebutJeu(), partie.getDateDerniereAction()).getSeconds();
        if (secondes < 30) {
            nouveauxBadges.add(BadgeType.VITESSE_ECLAIR);
        }
    }

    private void verifierSerieDeTrois(Joueur joueur, List<BadgeType> nouveauxBadges) {
        if (possedeBadge(joueur, BadgeType.SERIE_DE_TROIS)) return;

        List<Partie> dernieresParties = partieRepository.findByJoueurOrderByDateDerniereActionDesc(joueur);

        int victoiresConsecutives = 0;
        for (Partie p : dernieresParties) {
            if (p.isModeEntrainement()) continue;
            if (p.getStatut() == StatutPartie.TERMINEE) {
                victoiresConsecutives++;
                if (victoiresConsecutives >= 3) {
                    nouveauxBadges.add(BadgeType.SERIE_DE_TROIS);
                    return;
                }
            } else if (p.getStatut() == StatutPartie.ABANDONNEE) {
                return;
            }
        }
    }

    private void verifierPerseverant(Joueur joueur, List<BadgeType> nouveauxBadges) {
        if (possedeBadge(joueur, BadgeType.PERSEVERANT)) return;

        long totalParties = partieRepository.countByJoueurAndModeEntrainement(joueur, false)
                + partieRepository.countByJoueurAndModeEntrainement(joueur, true);

        if (totalParties >= 10) {
            nouveauxBadges.add(BadgeType.PERSEVERANT);
        }
    }

    private void verifierCompletionniste(Joueur joueur, List<BadgeType> nouveauxBadges) {
        if (possedeBadge(joueur, BadgeType.COMPLETIONNISTE)) return;

        if (joueur.getNumeroMaxAtteint() >= Niveaux.NOMBRE_NIVEAUX) {
            nouveauxBadges.add(BadgeType.COMPLETIONNISTE);
        }
    }

    private List<BadgeType> persister(Joueur joueur, List<BadgeType> types) {
        for (BadgeType type : types) {
            Badge badge = new Badge(joueur, type);
            badgeRepository.save(badge);
        }
        return types;
    }
}