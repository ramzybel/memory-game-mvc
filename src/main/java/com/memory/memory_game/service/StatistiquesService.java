package com.memory.memory_game.service;

import com.memory.memory_game.model.Joueur;
import com.memory.memory_game.model.Niveaux;
import com.memory.memory_game.model.Partie;
import com.memory.memory_game.model.StatutPartie;
import com.memory.memory_game.repository.PartieRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatistiquesService {

    private final PartieRepository partieRepository;

    public StatistiquesService(PartieRepository partieRepository) {
        this.partieRepository = partieRepository;
    }

    public Statistiques obtenirStatistiques(Joueur joueur) {
        List<Partie> toutesParties = partieRepository.findByJoueurOrderByDateDerniereActionDesc(joueur);

        long totalChallenge = toutesParties.stream()
                .filter(p -> !p.isModeEntrainement())
                .filter(p -> p.getStatut() == StatutPartie.TERMINEE || p.getStatut() == StatutPartie.ABANDONNEE)
                .count();

        long victoiresChallenge = toutesParties.stream()
                .filter(p -> !p.isModeEntrainement())
                .filter(p -> p.getStatut() == StatutPartie.TERMINEE)
                .count();

        long abandonsChallenge = totalChallenge - victoiresChallenge;

        double tauxVictoire = totalChallenge > 0
                ? (double) victoiresChallenge / totalChallenge * 100
                : 0;

        int meilleurScore = toutesParties.stream()
                .filter(p -> !p.isModeEntrainement())
                .filter(p -> p.getStatut() == StatutPartie.TERMINEE)
                .mapToInt(Partie::getScore)
                .max()
                .orElse(0);

        List<PointGraphique> evolutionScore = construireEvolutionScore(joueur);
        Map<Integer, Long> partiesParNiveau = construirePartiesParNiveau(toutesParties);
        RepartitionStatut repartition = new RepartitionStatut(victoiresChallenge, abandonsChallenge);
        List<Partie> historique = partieRepository.findHistoriqueChallengeByJoueur(joueur, PageRequest.of(0, 10));

        return new Statistiques(
                totalChallenge,
                victoiresChallenge,
                tauxVictoire,
                meilleurScore,
                evolutionScore,
                partiesParNiveau,
                repartition,
                historique
        );
    }

    private List<PointGraphique> construireEvolutionScore(Joueur joueur) {
        List<Partie> victoires = partieRepository.findVictoiresChronologiques(joueur);
        List<PointGraphique> points = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM HH:mm");

        int scoreCumul = 0;
        for (Partie p : victoires) {
            scoreCumul += p.getScore();
            points.add(new PointGraphique(
                    p.getDateDerniereAction().format(fmt),
                    scoreCumul
            ));
        }

        return points;
    }

    private Map<Integer, Long> construirePartiesParNiveau(List<Partie> parties) {
        Map<Integer, Long> map = new HashMap<>();
        for (int i = 1; i <= Niveaux.NOMBRE_NIVEAUX; i++) {
            map.put(i, 0L);
        }
        for (Partie p : parties) {
            if (!p.isModeEntrainement()
                    && (p.getStatut() == StatutPartie.TERMINEE || p.getStatut() == StatutPartie.ABANDONNEE)) {
                map.merge(p.getNumero(), 1L, Long::sum);
            }
        }
        return map;
    }

    public static class Statistiques {
        private final long totalParties;
        private final long victoires;
        private final double tauxVictoire;
        private final int meilleurScore;
        private final List<PointGraphique> evolutionScore;
        private final Map<Integer, Long> partiesParNiveau;
        private final RepartitionStatut repartition;
        private final List<Partie> historique;

        public Statistiques(long totalParties, long victoires, double tauxVictoire, int meilleurScore,
                            List<PointGraphique> evolutionScore, Map<Integer, Long> partiesParNiveau,
                            RepartitionStatut repartition, List<Partie> historique) {
            this.totalParties = totalParties;
            this.victoires = victoires;
            this.tauxVictoire = tauxVictoire;
            this.meilleurScore = meilleurScore;
            this.evolutionScore = evolutionScore;
            this.partiesParNiveau = partiesParNiveau;
            this.repartition = repartition;
            this.historique = historique;
        }

        public long getTotalParties() { return totalParties; }
        public long getVictoires() { return victoires; }
        public double getTauxVictoire() { return tauxVictoire; }
        public int getMeilleurScore() { return meilleurScore; }
        public List<PointGraphique> getEvolutionScore() { return evolutionScore; }
        public Map<Integer, Long> getPartiesParNiveau() { return partiesParNiveau; }
        public RepartitionStatut getRepartition() { return repartition; }
        public List<Partie> getHistorique() { return historique; }
    }

    public static class PointGraphique {
        private final String label;
        private final int valeur;

        public PointGraphique(String label, int valeur) {
            this.label = label;
            this.valeur = valeur;
        }

        public String getLabel() { return label; }
        public int getValeur() { return valeur; }
    }

    public static class RepartitionStatut {
        private final long victoires;
        private final long defaites;

        public RepartitionStatut(long victoires, long defaites) {
            this.victoires = victoires;
            this.defaites = defaites;
        }

        public long getVictoires() { return victoires; }
        public long getDefaites() { return defaites; }
    }
}