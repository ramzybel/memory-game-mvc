package com.memory.memory_game.repository;

import com.memory.memory_game.model.Joueur;
import com.memory.memory_game.model.Partie;
import com.memory.memory_game.model.StatutPartie;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PartieRepository extends JpaRepository<Partie, Long> {

    List<Partie> findByJoueurAndStatut(Joueur joueur, StatutPartie statut);

    List<Partie> findByJoueurAndModeEntrainementAndStatut(Joueur joueur, boolean modeEntrainement, StatutPartie statut);

    List<Partie> findByJoueurOrderByDateDerniereActionDesc(Joueur joueur);

    long countByJoueurAndModeEntrainement(Joueur joueur, boolean modeEntrainement);

    long countByJoueurAndStatutAndModeEntrainement(Joueur joueur, StatutPartie statut, boolean modeEntrainement);

    @Query("SELECT p FROM Partie p WHERE p.joueur = :joueur AND p.modeEntrainement = false AND p.statut IN ('TERMINEE', 'ABANDONNEE') ORDER BY p.dateDerniereAction DESC")
    List<Partie> findHistoriqueChallengeByJoueur(@Param("joueur") Joueur joueur, Pageable pageable);

    @Query("SELECT p FROM Partie p WHERE p.joueur = :joueur AND p.statut = 'TERMINEE' AND p.modeEntrainement = false ORDER BY p.dateDerniereAction ASC")
    List<Partie> findVictoiresChronologiques(@Param("joueur") Joueur joueur);
}