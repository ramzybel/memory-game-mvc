package com.memory.memory_game.repository;

import com.memory.memory_game.model.Joueur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JoueurRepository extends JpaRepository<Joueur, Long> {

    Optional<Joueur> findByNom(String nom);

    boolean existsByNom(String nom);

    List<Joueur> findTop10ByOrderByScoreTotalDesc();

    @Query("SELECT j FROM Joueur j WHERE LOWER(j.nom) LIKE LOWER(CONCAT(:prefix, '%')) AND j.id != :excludeId ORDER BY j.nom")
    List<Joueur> rechercherParNom(@Param("prefix") String prefix, @Param("excludeId") Long excludeId);
}