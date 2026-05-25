package com.saramago.gamification.repository;

import com.saramago.gamification.entity.Matricula;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MatriculaRepository extends JpaRepository<Matricula, Long> {

    List<Matricula> findByAlunoId(Long alunoId);

    List<Matricula> findByAlunoIdAndConcluido(Long alunoId, Boolean concluido);
}
