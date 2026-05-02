package com.memory.memory_game.model;

import jakarta.persistence.*;

@Entity
@Table(name = "carte")
public class Carte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "partie_id", nullable = false)
    private Partie partie;

    @Column(nullable = false)
    private int position;

    @Column(name = "image_id", nullable = false)
    private int imageId;

    @Column(name = "est_retournee", nullable = false)
    private boolean estRetournee = false;

    @Column(name = "est_trouvee", nullable = false)
    private boolean estTrouvee = false;

    public Carte() {
    }

    public Carte(Partie partie, int position, int imageId) {
        this.partie = partie;
        this.position = position;
        this.imageId = imageId;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Partie getPartie() { return partie; }
    public void setPartie(Partie partie) { this.partie = partie; }

    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }

    public int getImageId() { return imageId; }
    public void setImageId(int imageId) { this.imageId = imageId; }

    public boolean isEstRetournee() { return estRetournee; }
    public void setEstRetournee(boolean estRetournee) { this.estRetournee = estRetournee; }

    public boolean isEstTrouvee() { return estTrouvee; }
    public void setEstTrouvee(boolean estTrouvee) { this.estTrouvee = estTrouvee; }
}