package com.memory.memory_game.service;

import com.memory.memory_game.model.Amitie;
import com.memory.memory_game.model.Joueur;
import com.memory.memory_game.model.StatutAmitie;
import com.memory.memory_game.repository.AmitieRepository;
import com.memory.memory_game.repository.JoueurRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class AmitieService {

    private final AmitieRepository amitieRepository;
    private final JoueurRepository joueurRepository;

    public AmitieService(AmitieRepository amitieRepository, JoueurRepository joueurRepository) {
        this.amitieRepository = amitieRepository;
        this.joueurRepository = joueurRepository;
    }

    public Amitie envoyerDemande(Joueur demandeur, String nomCible) {
        if (demandeur.getNom().equalsIgnoreCase(nomCible)) {
            throw new IllegalArgumentException("Tu ne peux pas t'ajouter toi-même en ami");
        }

        Optional<Joueur> cibleOpt = joueurRepository.findByNom(nomCible);
        if (cibleOpt.isEmpty()) {
            throw new IllegalArgumentException("Aucun joueur trouvé avec le nom : " + nomCible);
        }
        Joueur cible = cibleOpt.get();

        Optional<Amitie> existante = amitieRepository.findRelation(demandeur, cible);
        if (existante.isPresent()) {
            Amitie a = existante.get();
            if (a.getStatut() == StatutAmitie.ACCEPTEE) {
                throw new IllegalArgumentException("Vous êtes déjà amis");
            } else {
                throw new IllegalArgumentException("Une demande est déjà en attente");
            }
        }

        Amitie amitie = new Amitie(demandeur, cible);
        return amitieRepository.save(amitie);
    }

    public Amitie accepterDemande(Joueur joueur, Long amitieId) {
        Amitie amitie = amitieRepository.findById(amitieId)
                .orElseThrow(() -> new IllegalArgumentException("Demande introuvable"));

        if (!amitie.getJoueurB().getId().equals(joueur.getId())) {
            throw new IllegalArgumentException("Cette demande ne t'est pas adressée");
        }

        if (amitie.getStatut() != StatutAmitie.EN_ATTENTE) {
            throw new IllegalArgumentException("Cette demande n'est plus en attente");
        }

        amitie.setStatut(StatutAmitie.ACCEPTEE);
        amitie.setDateReponse(LocalDateTime.now());
        return amitieRepository.save(amitie);
    }

    public void refuserDemande(Joueur joueur, Long amitieId) {
        Amitie amitie = amitieRepository.findById(amitieId)
                .orElseThrow(() -> new IllegalArgumentException("Demande introuvable"));

        if (!amitie.getJoueurB().getId().equals(joueur.getId())) {
            throw new IllegalArgumentException("Cette demande ne t'est pas adressée");
        }

        if (amitie.getStatut() != StatutAmitie.EN_ATTENTE) {
            throw new IllegalArgumentException("Cette demande n'est plus en attente");
        }

        amitieRepository.delete(amitie);
    }

    public void annulerDemande(Joueur joueur, Long amitieId) {
        Amitie amitie = amitieRepository.findById(amitieId)
                .orElseThrow(() -> new IllegalArgumentException("Demande introuvable"));

        if (!amitie.getJoueurA().getId().equals(joueur.getId())) {
            throw new IllegalArgumentException("Tu n'es pas l'expéditeur de cette demande");
        }

        if (amitie.getStatut() != StatutAmitie.EN_ATTENTE) {
            throw new IllegalArgumentException("Impossible d'annuler cette demande");
        }

        amitieRepository.delete(amitie);
    }

    public void supprimerAmi(Joueur joueur, Long amitieId) {
        Amitie amitie = amitieRepository.findById(amitieId)
                .orElseThrow(() -> new IllegalArgumentException("Amitié introuvable"));

        if (!amitie.getJoueurA().getId().equals(joueur.getId())
                && !amitie.getJoueurB().getId().equals(joueur.getId())) {
            throw new IllegalArgumentException("Cette amitié ne te concerne pas");
        }

        amitieRepository.delete(amitie);
    }

    public List<Amitie> obtenirAmis(Joueur joueur) {
        return amitieRepository.findAmisAcceptes(joueur);
    }

    public List<Amitie> obtenirDemandesRecues(Joueur joueur) {
        return amitieRepository.findDemandesRecues(joueur);
    }

    public List<Amitie> obtenirDemandesEnvoyees(Joueur joueur) {
        return amitieRepository.findDemandesEnvoyees(joueur);
    }

    public long compterDemandesRecues(Joueur joueur) {
        return amitieRepository.countDemandesRecues(joueur);
    }

    public List<Joueur> rechercherJoueurs(String prefix, Joueur demandeur) {
        if (prefix == null || prefix.trim().length() < 2) {
            return List.of();
        }
        return joueurRepository.rechercherParNom(prefix.trim(), demandeur.getId());
    }

    public List<Joueur> obtenirClassementAmis(Joueur joueur) {
        List<Amitie> amis = obtenirAmis(joueur);
        List<Joueur> joueurs = new java.util.ArrayList<>();
        joueurs.add(joueur);
        for (Amitie a : amis) {
            joueurs.add(a.getAutreJoueur(joueur));
        }
        joueurs.sort((a, b) -> Integer.compare(b.getScoreTotal(), a.getScoreTotal()));
        return joueurs;
    }
}