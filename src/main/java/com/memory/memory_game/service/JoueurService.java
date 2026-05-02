package com.memory.memory_game.service;

import com.memory.memory_game.model.Joueur;
import com.memory.memory_game.repository.JoueurRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class JoueurService {

    private final JoueurRepository joueurRepository;

    public JoueurService(JoueurRepository joueurRepository) {
        this.joueurRepository = joueurRepository;
    }

    public Optional<Joueur> trouverParId(Long id) {
        return joueurRepository.findById(id);
    }

    public Joueur ajouterScore(Joueur joueur, int scorePartie) {
        joueur.setScoreTotal(joueur.getScoreTotal() + scorePartie);
        return joueurRepository.save(joueur);
    }

    public Joueur mettreAJourNumeroMax(Joueur joueur, int numeroAtteint) {
        if (numeroAtteint > joueur.getNumeroMaxAtteint()) {
            joueur.setNumeroMaxAtteint(numeroAtteint);
            return joueurRepository.save(joueur);
        }
        return joueur;
    }

    public Joueur incrementerPartiesGagnees(Joueur joueur) {
        joueur.setPartiesGagnees(joueur.getPartiesGagnees() + 1);
        return joueurRepository.save(joueur);
    }

    public List<Joueur> obtenirClassement() {
        return joueurRepository.findTop10ByOrderByScoreTotalDesc();
    }
    public Joueur mettreAJourAvatar(Joueur joueur, String avatarEmoji, String avatarCouleur) {
        if (avatarEmoji != null && !avatarEmoji.isEmpty()) {
            joueur.setAvatarEmoji(avatarEmoji);
        } else {
            joueur.setAvatarEmoji(null);
        }
        if (avatarCouleur != null && avatarCouleur.matches("^#[0-9a-fA-F]{6}$")) {
            joueur.setAvatarCouleur(avatarCouleur);
        }
        return joueurRepository.save(joueur);
    }

    public Joueur mettreAJourTheme(Joueur joueur, String theme) {
        if (theme != null && (theme.equals("midnight") || theme.equals("aurora") || theme.equals("light"))) {
            joueur.setTheme(theme);
            return joueurRepository.save(joueur);
        }
        return joueur;
    }

    public Joueur changerMotDePasse(Joueur joueur, String nouveauHash, String nouveauSel) {
        joueur.setMotDePasseHash(nouveauHash);
        joueur.setSel(nouveauSel);
        return joueurRepository.save(joueur);
    }

    public Joueur ajouterCredits(Joueur joueur, int montant) {
        joueur.setCredits(joueur.getCredits() + montant);
        return joueurRepository.save(joueur);
    }

    public Joueur debiterCredits(Joueur joueur, int montant) {
        if (joueur.getCredits() < montant) {
            throw new IllegalArgumentException("Crédits insuffisants");
        }
        joueur.setCredits(joueur.getCredits() - montant);
        return joueurRepository.save(joueur);
    }

    public int getCreditsParVictoire(int numero) {
        if (numero <= 2) return 1;
        if (numero <= 4) return 2;
        return 3;
    }
}