package com.memory.memory_game.repository;

import com.memory.memory_game.model.Badge;
import com.memory.memory_game.model.BadgeType;
import com.memory.memory_game.model.Joueur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BadgeRepository extends JpaRepository<Badge, Long> {

    List<Badge> findByJoueurOrderByDateDeblocageDesc(Joueur joueur);

    boolean existsByJoueurAndType(Joueur joueur, BadgeType type);
}