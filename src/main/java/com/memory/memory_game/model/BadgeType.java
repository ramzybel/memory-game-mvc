package com.memory.memory_game.model;

public enum BadgeType {
    PREMIERE_VICTOIRE("Première victoire", "Gagne ta toute première partie", "🎉"),
    PERFORMANCE_PARFAITE("Performance parfaite", "Gagne une partie sans aucune erreur", "⭐"),
    VITESSE_ECLAIR("Vitesse éclair", "Gagne un niveau 1 ou 2 en moins de 30 secondes", "⚡"),
    SERIE_DE_TROIS("Série de 3", "Gagne 3 parties d'affilée sans en perdre", "🔥"),
    PERSEVERANT("Persévérant", "Joue 10 parties au total", "💪"),
    COMPLETIONNISTE("Complétionniste", "Gagne les 6 niveaux en mode Challenge", "👑");

    private final String nom;
    private final String description;
    private final String icone;

    BadgeType(String nom, String description, String icone) {
        this.nom = nom;
        this.description = description;
        this.icone = icone;
    }

    public String getNom() { return nom; }
    public String getDescription() { return description; }
    public String getIcone() { return icone; }
}