# Memory Game — TP Java EE / Spring MVC

Application web de jeu de mémoire développée dans le cadre du module **Architecture Web JEE** — **Master 1 ISII — 2025/2026**.

Le projet consiste à réaliser un jeu de réflexion monojoueur accessible depuis un navigateur, avec une architecture web basée sur **Spring MVC**, **Thymeleaf**, **JPA/Hibernate** et une base de données relationnelle **H2**.

---

## Informations du projet

- **Étudiant** : BELAIBOUD Ramzy Kamel
- **Matricule** : 212131086778
- **Groupe** : Groupe 1
- **Module** : Architecture Web JEE
- **Niveau** : Master 1 ISII
- **Année universitaire** : 2025/2026

### Note sur la réalisation individuelle

Le projet a été réalisé individuellement.

L'énoncé demandait initialement un travail en binôme, cependant je n'ai pas pu trouver de binôme malgré plusieurs demandes auprès de mes camarades. Je m'excuse sincèrement pour cette situation et pour tout désagrément que cela pourrait causer. J'ai néanmoins essayé de réaliser le projet de manière complète, sérieuse et structurée, en respectant au maximum les consignes demandées.

---

## Description du jeu

**Memory Game** est un jeu de réflexion basé sur la mémorisation visuelle.

Le joueur doit retrouver toutes les paires de cartes identiques cachées dans une grille. Au début de chaque partie, les cartes sont révélées pendant une courte phase de mémorisation, puis elles se retournent. Le joueur doit ensuite retrouver les paires en limitant ses erreurs et en respectant le temps disponible selon le niveau.

L'application propose :

- un système d'inscription et de connexion ;
- une progression sur plusieurs niveaux ;
- un mode Challenge chronométré ;
- un mode Entraînement sauvegardable ;
- un système de score ;
- des crédits et aides en jeu ;
- des badges ;
- des statistiques ;
- un classement ;
- un système d'amis ;
- une base de données persistante.

---

## Technologies utilisées

- **Java 21**
- **Maven**
- **Spring MVC 6.1.10**
- **Thymeleaf 3.1.2**
- **Spring Data JPA 3.3.1**
- **Hibernate 6.5.2.Final**
- **H2 Database 2.2.224** en mode fichier
- **HikariCP 5.1.0**
- **Apache Tomcat 10.1.26**
- **HTML5 / CSS3 / JavaScript**
- **Chart.js** pour les graphiques statistiques

Le projet utilise une configuration Spring MVC classique avec fichiers XML, sans Spring Boot.

---

## Prérequis

Avant de lancer l'application, il faut installer :

- **Java JDK 21** ou supérieur ;
- **Maven 3.x** ;
- **Apache Tomcat 10.x** si vous souhaitez déployer le fichier WAR manuellement ;
- un navigateur web moderne.

Vérification rapide :

```bash
java -version
mvn -version