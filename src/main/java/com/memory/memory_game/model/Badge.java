package com.memory.memory_game.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "badge")
public class Badge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "joueur_id", nullable = false)
    private Joueur joueur;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private BadgeType type;

    @Column(name = "date_deblocage", nullable = false)
    private LocalDateTime dateDeblocage;

    public Badge() {
    }

    public Badge(Joueur joueur, BadgeType type) {
        this.joueur = joueur;
        this.type = type;
        this.dateDeblocage = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Joueur getJoueur() { return joueur; }
    public void setJoueur(Joueur joueur) { this.joueur = joueur; }

    public BadgeType getType() { return type; }
    public void setType(BadgeType type) { this.type = type; }

    public LocalDateTime getDateDeblocage() { return dateDeblocage; }
    public void setDateDeblocage(LocalDateTime dateDeblocage) { this.dateDeblocage = dateDeblocage; }
}