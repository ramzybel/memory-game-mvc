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
- **Dépôt GitHub** : https://github.com/ramzybel/memory-game-mvc
- **Rapport et vidéo de démonstration** :
https://drive.google.com/drive/folders/10dLWXuuD0fbtFENr5QZEs1sxTxC4GcTv?usp=sharing

### Note sur la réalisation individuelle

Le projet a été réalisé individuellement.

L'énoncé demandait initialement un travail en binôme. Cependant, je n'ai pas pu trouver de binôme malgré plusieurs demandes auprès de mes camarades. Je m'excuse sincèrement pour cette situation et pour tout désagrément que cela pourrait causer. J'ai néanmoins essayé de réaliser le projet de manière complète, sérieuse et structurée, en respectant au maximum les consignes demandées.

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
```

---

## Lancement rapide avec Maven Cargo

Cette méthode est la plus simple si le plugin Cargo est configuré dans `pom.xml`.

À la racine du projet, exécuter :

```bash
mvn clean package cargo:run
```

Puis ouvrir le navigateur à l'adresse :

```text
http://localhost:8080/
```

Pour arrêter le serveur, arrêter simplement le processus Maven/Tomcat depuis le terminal ou depuis IntelliJ.

---

## Lancement manuel avec Tomcat

### Étape 1 — Compiler le projet

À la racine du projet :

```bash
mvn clean package
```

Cette commande génère le fichier WAR dans :

```text
target/memory-game.war
```

### Étape 2 — Déployer sur Tomcat

Ouvrir le dossier d'installation de Tomcat, par exemple sous Windows :

```text
C:\Tomcat10\
```

ou sous Linux/Mac :

```text
/opt/tomcat10/
```

Supprimer les anciens fichiers si nécessaire :

```text
webapps/ROOT/
webapps/ROOT.war
```

Copier le fichier :

```text
target/memory-game.war
```

dans :

```text
webapps/
```

Puis le renommer en :

```text
ROOT.war
```

### Étape 3 — Lancer Tomcat

Sous Windows :

```bash
cd C:\Tomcat10\bin
startup.bat
```

Sous Linux/Mac :

```bash
cd /opt/tomcat10/bin
./startup.sh
```

### Étape 4 — Accéder à l'application

Ouvrir :

```text
http://localhost:8080/
```

---

## Configuration de la base de données H2

L'application utilise une base de données **H2 en mode fichier**, ce qui permet de conserver les données après l'arrêt du serveur.

La configuration se trouve dans :

```text
src/main/webapp/WEB-INF/applicationContext.xml
```

Exemple de configuration :

```xml
<property name="jdbcUrl"
          value="jdbc:h2:file:C:/Dev/memory-game-data/memorydb;DB_CLOSE_ON_EXIT=FALSE"/>
```

Si nécessaire, remplacer le chemin par un chemin valide sur votre machine.

Exemples :

```text
Windows : C:/Users/<votre-nom>/memory-game-data/memorydb
Linux/Mac : /home/<votre-nom>/memory-game-data/memorydb
```

Le dossier et la base sont créés automatiquement au premier lancement si le chemin est valide.

Important : garder `hibernate.hbm2ddl.auto=update` dans `applicationContext.xml` pour éviter la suppression des données à chaque redémarrage.

---

## Comptes de démonstration

Si le fichier de base de données fourni avec le projet est conservé, deux comptes de démonstration sont disponibles :

| Identifiant | Mot de passe | Profil |
|---|---|---|
| `admin` | `admin123` | Compte avancé avec plusieurs niveaux, crédits et badges |
| `ramzybel` | `password` | Compte standard pour tester la progression |

Il est aussi possible de créer un nouveau compte depuis la page d'inscription.

Si vous changez le chemin de la base H2 vers une nouvelle base vide, les comptes de démonstration ne seront pas présents. Dans ce cas, il suffit de créer un nouveau compte via l'interface d'inscription.

---

## Console H2

La console H2 permet de consulter directement les données enregistrées dans la base.

Une fois Tomcat lancé, ouvrir :

```text
http://localhost:8080/h2-console/
```

Utiliser les paramètres suivants :

```text
JDBC URL : jdbc:h2:file:C:/Dev/memory-game-data/memorydb;DB_CLOSE_ON_EXIT=FALSE
User Name : sa
Password :
```

Le mot de passe est vide.

Quelques requêtes utiles :

```sql
SELECT * FROM JOUEUR;
SELECT * FROM PARTIE;
SELECT * FROM CARTE;
SELECT * FROM BADGE;
SELECT * FROM AMITIE;
```

Attention : il faut utiliser la même URL JDBC que celle déclarée dans `applicationContext.xml`.

---

## Structure du projet

```text
memory-game-mvc/
├── pom.xml
├── README.md
├── game-data/
├── src/main/
│   ├── java/com/memory/memory_game/
│   │   ├── controller/
│   │   ├── service/
│   │   ├── repository/
│   │   └── model/
│   │
│   └── webapp/
│       ├── css/
│       ├── images/
│       └── WEB-INF/
│           ├── web.xml
│           ├── applicationContext.xml
│           ├── dispatcher-servlet.xml
│           └── templates/
│               ├── fragments/
│               ├── connexion.html
│               ├── inscription.html
│               ├── accueil.html
│               ├── jeu.html
│               ├── victoire.html
│               ├── defaite.html
│               ├── badges.html
│               ├── statistiques.html
│               ├── amis.html
│               ├── profil.html
│               └── classement.html
└── target/
```

Remarque : le dossier `target/` est généré automatiquement par Maven et ne doit pas être versionné sur GitHub.

---

## Fonctionnalités principales

### Authentification

- inscription d'un nouveau joueur ;
- connexion ;
- déconnexion ;
- changement de mot de passe ;
- hachage du mot de passe avec SHA-256 et sel cryptographique.

### Jeu

- jeu Memory monojoueur ;
- 6 niveaux de difficulté ;
- phase de mémorisation ;
- mode Challenge chronométré ;
- mode Entraînement libre ;
- gestion des erreurs ;
- calcul du score ;
- sauvegarde et reprise des parties d'entraînement.

### Progression

- score total ;
- niveaux débloqués progressivement ;
- nombre de parties gagnées ;
- crédits gagnés après les victoires.

### Aides et crédits

- système de crédits ;
- révélation temporaire des cartes contre crédits ;
- pénalité de score en cas d'utilisation d'aide.

### Badges

- première victoire ;
- performance parfaite ;
- vitesse éclair ;
- série de victoires ;
- persévérance ;
- complétionniste.

### Statistiques

- historique des parties ;
- taux de victoire ;
- meilleur score ;
- évolution du score ;
- graphiques avec Chart.js.

### Social

- recherche de joueurs ;
- demandes d'amis ;
- acceptation/refus ;
- liste d'amis ;
- classement entre amis.

### Personnalisation

- choix d'un avatar ;
- choix d'une couleur ;
- choix d'un thème graphique :
    - Midnight ;
    - Aurora ;
    - Light.

---

## Architecture générale

Le projet suit une architecture en couches basée sur le modèle **MVC** :

```text
Navigateur
   ↓
DispatcherServlet
   ↓
Contrôleurs Spring MVC
   ↓
Services métier
   ↓
Repositories Spring Data JPA
   ↓
Base de données H2
```

### Rôle des couches

- `controller/` : reçoit les requêtes HTTP et retourne les vues Thymeleaf ;
- `service/` : contient la logique métier du jeu ;
- `repository/` : assure l'accès aux données avec Spring Data JPA ;
- `model/` : contient les entités JPA et énumérations ;
- `templates/` : contient les pages HTML Thymeleaf.

---

## Tables principales de la base de données

| Table | Rôle |
|---|---|
| `JOUEUR` | comptes utilisateurs, scores, progression, crédits et préférences |
| `PARTIE` | parties jouées, sauvegardées ou abandonnées |
| `CARTE` | cartes associées à chaque partie |
| `BADGE` | badges débloqués par les joueurs |
| `AMITIE` | demandes et relations d'amitié entre joueurs |

---

## Scénario de test conseillé

Pour vérifier rapidement le fonctionnement :

1. lancer Tomcat ;
2. ouvrir `http://localhost:8080/` ;
3. se connecter avec `admin / admin123` ou créer un nouveau compte ;
4. lancer une partie en mode Challenge ;
5. retourner quelques cartes ;
6. terminer ou abandonner la partie ;
7. ouvrir `/h2-console/` ;
8. vérifier les données dans les tables `JOUEUR`, `PARTIE`, `CARTE`, `BADGE` et `AMITIE`.

---

## Démonstration vidéo

La vidéo de démonstration montre :

- le lancement de l'application ;
- la connexion d'un joueur ;
- le lancement d'une partie ;
- l'interaction avec la grille de cartes ;
- les pages principales ;
- l'accès à la console H2 ;
- les données enregistrées dans la base.

---

## Remarques importantes

- Le projet est une application Spring MVC classique, sans Spring Boot.
- La base H2 est en mode fichier afin de conserver les données.
- Les données de démonstration dépendent du fichier `.mv.db` fourni et du chemin configuré dans `applicationContext.xml`.
- Le dossier `target/` ne doit pas être versionné sur GitHub.
- Les dossiers de configuration IDE comme `.idea/` ne doivent pas être versionnés.
- Le repository GitHub doit rester public et ne doit pas être supprimé avant la délibération annuelle.

---

## Auteur

**BELAIBOUD Ramzy Kamel**  
Master 1 ISII — Groupe 1  
Matricule : 212131086778

---

## Licence

Projet académique réalisé dans le cadre du module **Architecture Web JEE** — Master 1 ISII — Année universitaire 2025/2026.
