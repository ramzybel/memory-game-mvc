package com.memory.memory_game.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "amitie",
        uniqueConstraints = @UniqueConstraint(columnNames = {"joueur_a_id", "joueur_b_id"}))
public class Amitie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "joueur_a_id", nullable = false)
    private Joueur joueurA;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "joueur_b_id", nullable = false)
    private Joueur joueurB;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutAmitie statut;

    @Column(name = "date_demande", nullable = false)
    private LocalDateTime dateDemande;

    @Column(name = "date_reponse")
    private LocalDateTime dateReponse;

    public Amitie() {
    }

    public Amitie(Joueur joueurA, Joueur joueurB) {
        this.joueurA = joueurA;
        this.joueurB = joueurB;
        this.statut = StatutAmitie.EN_ATTENTE;
        this.dateDemande = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Joueur getJoueurA() { return joueurA; }
    public void setJoueurA(Joueur joueurA) { this.joueurA = joueurA; }

    public Joueur getJoueurB() { return joueurB; }
    public void setJoueurB(Joueur joueurB) { this.joueurB = joueurB; }

    public StatutAmitie getStatut() { return statut; }
    public void setStatut(StatutAmitie statut) { this.statut = statut; }

    public LocalDateTime getDateDemande() { return dateDemande; }
    public void setDateDemande(LocalDateTime dateDemande) { this.dateDemande = dateDemande; }

    public LocalDateTime getDateReponse() { return dateReponse; }
    public void setDateReponse(LocalDateTime dateReponse) { this.dateReponse = dateReponse; }

    public Joueur getAutreJoueur(Joueur joueur) {
        if (joueurA.getId().equals(joueur.getId())) {
            return joueurB;
        }
        return joueurA;
    }
}