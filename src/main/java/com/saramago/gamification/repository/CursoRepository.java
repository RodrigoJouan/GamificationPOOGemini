package com.saramago.gamification.repository;

import com.saramago.gamification.entity.Curso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CursoRepository extends JpaRepository<Curso, Long> {

    List<Curso> findByCategoria(String categoria);

    List<Curso> findByPremium(Boolean premium);
}
