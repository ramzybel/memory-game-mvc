package com.memory.memory_game.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "partie")
public class Partie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "joueur_id", nullable = false)
    private Joueur joueur;

    @Column(nullable = false)
    private int numero;

    @Column(name = "mode_entrainement", nullable = false)
    private boolean modeEntrainement = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutPartie statut;

    @Column(nullable = false)
    private int erreurs = 0;

    @Column(nullable = false)
    private int score = 0;

    @Column(name = "aides_utilisees", nullable = false)
    private int aidesUtilisees = 0;

    @Column(name = "credits_depenses", nullable = false)
    private int creditsDepenses = 0;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_debut_jeu")
    private LocalDateTime dateDebutJeu;

    @Column(name = "date_derniere_action", nullable = false)
    private LocalDateTime dateDerniereAction;

    @OneToMany(mappedBy = "partie", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Carte> cartes = new ArrayList<>();

    public Partie() {
    }

    public Partie(Joueur joueur, int numero, boolean modeEntrainement) {
        this.joueur = joueur;
        this.numero = numero;
        this.modeEntrainement = modeEntrainement;
        this.statut = StatutPartie.EN_MEMORISATION;
        this.dateCreation = LocalDateTime.now();
        this.dateDerniereAction = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Joueur getJoueur() { return joueur; }
    public void setJoueur(Joueur joueur) { this.joueur = joueur; }

    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }

    public boolean isModeEntrainement() { return modeEntrainement; }
    public void setModeEntrainement(boolean modeEntrainement) { this.modeEntrainement = modeEntrainement; }

    public StatutPartie getStatut() { return statut; }
    public void setStatut(StatutPartie statut) { this.statut = statut; }

    public int getErreurs() { return erreurs; }
    public void setErreurs(int erreurs) { this.erreurs = erreurs; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public int getAidesUtilisees() { return aidesUtilisees; }
    public void setAidesUtilisees(int aidesUtilisees) { this.aidesUtilisees = aidesUtilisees; }

    public int getCreditsDepenses() { return creditsDepenses; }
    public void setCreditsDepenses(int creditsDepenses) { this.creditsDepenses = creditsDepenses; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    public LocalDateTime getDateDebutJeu() { return dateDebutJeu; }
    public void setDateDebutJeu(LocalDateTime dateDebutJeu) { this.dateDebutJeu = dateDebutJeu; }

    public LocalDateTime getDateDerniereAction() { return dateDerniereAction; }
    public void setDateDerniereAction(LocalDateTime dateDerniereAction) { this.dateDerniereAction = dateDerniereAction; }

    public List<Carte> getCartes() { return cartes; }
    public void setCartes(List<Carte> cartes) { this.cartes = cartes; }
}