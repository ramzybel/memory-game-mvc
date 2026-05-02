package com.memory.memory_game.model;

public class Niveaux {

    public static final int NOMBRE_NIVEAUX = 6;

    public static int getNombrePaires(int numero) {
        return switch (numero) {
            case 1 -> 4;
            case 2 -> 6;
            case 3 -> 8;
            case 4 -> 10;
            case 5 -> 12;
            case 6 -> 15;
            default -> 4;
        };
    }

    public static int getTempsMax(int numero) {
        return switch (numero) {
            case 1 -> 90;
            case 2 -> 120;
            case 3 -> 150;
            case 4 -> 180;
            case 5 -> 180;
            case 6 -> 210;
            default -> 90;
        };
    }

    public static int getErreursMax(int numero) {
        return switch (numero) {
            case 1 -> 5;
            case 2 -> 6;
            case 3 -> 7;
            case 4 -> 8;
            case 5 -> 9;
            case 6 -> 10;
            default -> 5;
        };
    }

    public static int getCoefficient(int numero) {
        return switch (numero) {
            case 1, 2 -> 1;
            case 3, 4 -> 2;
            case 5, 6 -> 3;
            default -> 1;
        };
    }

    public static int getDureeMemorisation(int numero) {
        return switch (numero) {
            case 1, 2 -> 1500;
            case 3, 4 -> 2000;
            case 5, 6 -> 3000;
            default -> 1500;
        };
    }

    public static int getNombreColonnes(int numero) {
        return switch (numero) {
            case 1 -> 4;
            case 2 -> 4;
            case 3 -> 4;
            case 4 -> 5;
            case 5 -> 6;
            case 6 -> 6;
            default -> 4;
        };
    }

    public static String getDifficulte(int numero) {
        if (numero <= 2) return "Facile";
        if (numero <= 4) return "Moyen";
        return "Difficile";
    }

    public static boolean estDebloque(int numero, int numeroMaxAtteint) {
        if (numero == 1) return true;
        return numero <= numeroMaxAtteint + 1;
    }
}