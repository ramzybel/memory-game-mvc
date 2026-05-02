package com.memory.memory_game.repository;

import com.memory.memory_game.model.Amitie;
import com.memory.memory_game.model.Joueur;
import com.memory.memory_game.model.StatutAmitie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AmitieRepository extends JpaRepository<Amitie, Long> {

    @Query("SELECT a FROM Amitie a WHERE " +
            "(a.joueurA = :j1 AND a.joueurB = :j2) OR " +
            "(a.joueurA = :j2 AND a.joueurB = :j1)")
    Optional<Amitie> findRelation(@Param("j1") Joueur j1, @Param("j2") Joueur j2);

    @Query("SELECT a FROM Amitie a WHERE " +
            "(a.joueurA = :joueur OR a.joueurB = :joueur) AND a.statut = 'ACCEPTEE' " +
            "ORDER BY a.dateReponse DESC")
    List<Amitie> findAmisAcceptes(@Param("joueur") Joueur joueur);

    @Query("SELECT a FROM Amitie a WHERE " +
            "a.joueurB = :joueur AND a.statut = 'EN_ATTENTE' " +
            "ORDER BY a.dateDemande DESC")
    List<Amitie> findDemandesRecues(@Param("joueur") Joueur joueur);

    @Query("SELECT a FROM Amitie a WHERE " +
            "a.joueurA = :joueur AND a.statut = 'EN_ATTENTE' " +
            "ORDER BY a.dateDemande DESC")
    List<Amitie> findDemandesEnvoyees(@Param("joueur") Joueur joueur);

    @Query("SELECT COUNT(a) FROM Amitie a WHERE " +
            "a.joueurB = :joueur AND a.statut = 'EN_ATTENTE'")
    long countDemandesRecues(@Param("joueur") Joueur joueur);
}