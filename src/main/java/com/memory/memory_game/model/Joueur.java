package com.memory.memory_game.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "joueur")
public class Joueur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String nom;

    @Column(name = "mot_de_passe_hash", nullable = false, length = 64)
    private String motDePasseHash;

    @Column(nullable = false, length = 32)
    private String sel;

    @Column(name = "score_total", nullable = false)
    private int scoreTotal = 0;

    @Column(name = "numero_max_atteint", nullable = false)
    private int numeroMaxAtteint = 0;

    @Column(name = "parties_gagnees", nullable = false)
    private int partiesGagnees = 0;

    @Column(nullable = false)
    private int credits = 10;

    @Column(name = "avatar_emoji", length = 10)
    private String avatarEmoji;

    @Column(name = "avatar_couleur", length = 7)
    private String avatarCouleur;

    @Column(nullable = false, length = 20)
    private String theme = "midnight";

    @Column(name = "date_inscription", nullable = false)
    private LocalDateTime dateInscription;

    @OneToMany(mappedBy = "joueur", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Partie> parties = new ArrayList<>();

    public Joueur() {
    }

    public Joueur(String nom, String motDePasseHash, String sel) {
        this.nom = nom;
        this.motDePasseHash = motDePasseHash;
        this.sel = sel;
        this.dateInscription = LocalDateTime.now();
        this.avatarCouleur = genererCouleurDepuisNom(nom);
    }

    public static String genererCouleurDepuisNom(String nom) {
        String[] couleurs = {
                "#3b82f6", "#8b5cf6", "#ec4899", "#f59e0b",
                "#10b981", "#06b6d4", "#ef4444", "#6366f1"
        };
        int hash = Math.abs(nom.hashCode());
        return couleurs[hash % couleurs.length];
    }

    public String getInitiale() {
        return nom != null && !nom.isEmpty()
                ? nom.substring(0, 1).toUpperCase()
                : "?";
    }

    public String getAvatarAffichage() {
        return avatarEmoji != null && !avatarEmoji.isEmpty() ? avatarEmoji : getInitiale();
    }

    public boolean isAvatarEmoji() {
        return avatarEmoji != null && !avatarEmoji.isEmpty();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getMotDePasseHash() { return motDePasseHash; }
    public void setMotDePasseHash(String motDePasseHash) { this.motDePasseHash = motDePasseHash; }

    public String getSel() { return sel; }
    public void setSel(String sel) { this.sel = sel; }

    public int getScoreTotal() { return scoreTotal; }
    public void setScoreTotal(int scoreTotal) { this.scoreTotal = scoreTotal; }

    public int getNumeroMaxAtteint() { return numeroMaxAtteint; }
    public void setNumeroMaxAtteint(int numeroMaxAtteint) { this.numeroMaxAtteint = numeroMaxAtteint; }

    public int getPartiesGagnees() { return partiesGagnees; }
    public void setPartiesGagnees(int partiesGagnees) { this.partiesGagnees = partiesGagnees; }

    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }

    public String getAvatarEmoji() { return avatarEmoji; }
    public void setAvatarEmoji(String avatarEmoji) { this.avatarEmoji = avatarEmoji; }

    public String getAvatarCouleur() { return avatarCouleur; }
    public void setAvatarCouleur(String avatarCouleur) { this.avatarCouleur = avatarCouleur; }

    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }

    public LocalDateTime getDateInscription() { return dateInscription; }
    public void setDateInscription(LocalDateTime dateInscription) { this.dateInscription = dateInscription; }

    public List<Partie> getParties() { return parties; }
    public void setParties(List<Partie> parties) { this.parties = parties; }
}