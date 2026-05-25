package com.saramago.gamification.repository;

import com.saramago.gamification.entity.Aluno;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositório de Aluno - camada de persistência (Clean Architecture).
 * Abstrai operações JPA seguindo o princípio de Inversão de Dependência (DIP).
 */
@Repository
public interface AlunoRepository extends JpaRepository<Aluno, Long> {

    Optional<Aluno> findByEmail(String email);

    /**
     * Busca o aluno com maior engajamento no fórum no mês corrente.
     * Critério: maior soma de tópicos + comentários úteis.
     */
    @Query("SELECT a FROM Aluno a ORDER BY (a.topicosForum + a.comentariosUteis) DESC")
    List<Aluno> findRankingForum();
}
