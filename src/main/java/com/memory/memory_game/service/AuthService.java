package com.memory.memory_game.service;

import com.memory.memory_game.model.Joueur;
import com.memory.memory_game.repository.JoueurRepository;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Optional;

@Service
public class AuthService {

    private final JoueurRepository joueurRepository;

    public AuthService(JoueurRepository joueurRepository) {
        this.joueurRepository = joueurRepository;
    }

    public String genererSel() {
        SecureRandom random = new SecureRandom();
        byte[] selBytes = new byte[16];
        random.nextBytes(selBytes);
        return Base64.getEncoder().encodeToString(selBytes);
    }

    public String hacher(String motDePasse, String sel) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String saisieSalee = motDePasse + sel;
            byte[] hashBytes = digest.digest(saisieSalee.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Algorithme SHA-256 introuvable", e);
        }
    }

    public Joueur inscrire(String nom, String motDePasse) {
        if (nom == null || nom.length() < 3 || nom.length() > 20) {
            throw new IllegalArgumentException("Le nom doit contenir entre 3 et 20 caractères");
        }
        if (!nom.matches("^[a-zA-Z0-9]+$")) {
            throw new IllegalArgumentException("Le nom ne peut contenir que des lettres et des chiffres");
        }
        if (motDePasse == null || motDePasse.length() < 6) {
            throw new IllegalArgumentException("Le mot de passe doit contenir au moins 6 caractères");
        }
        if (joueurRepository.existsByNom(nom)) {
            throw new IllegalArgumentException("Ce nom est déjà utilisé");
        }

        String sel = genererSel();
        String hash = hacher(motDePasse, sel);
        Joueur joueur = new Joueur(nom, hash, sel);
        return joueurRepository.save(joueur);
    }

    public Optional<Joueur> authentifier(String nom, String motDePasse) {
        Optional<Joueur> joueurOpt = joueurRepository.findByNom(nom);
        if (joueurOpt.isEmpty()) {
            return Optional.empty();
        }
        Joueur joueur = joueurOpt.get();
        String hashSaisie = hacher(motDePasse, joueur.getSel());
        if (hashSaisie.equals(joueur.getMotDePasseHash())) {
            return Optional.of(joueur);
        }
        return Optional.empty();
    }
}