package com.memory.memory_game.repository;

import com.memory.memory_game.model.Carte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CarteRepository extends JpaRepository<Carte, Long> {

    List<Carte> findByPartieId(Long partieId);
}