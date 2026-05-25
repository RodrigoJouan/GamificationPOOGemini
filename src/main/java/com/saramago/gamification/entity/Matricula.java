package com.saramago.gamification.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entidade Matricula - relação entre Aluno e Curso, com nota e status.
 * É a entidade que dispara as regras de gamificação ao ser concluída.
 */
@Entity
@Table(name = "matriculas")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Matricula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aluno_id")
    private Aluno aluno;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "curso_id")
    private Curso curso;

    @Column(nullable = false)
    @Builder.Default
    private Boolean concluido = false;

    @Column
    private Double nota;

    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime dataMatricula = LocalDateTime.now();

    /**
     * Regra de domínio:
     * Verifica se o aluno tem direito a 3 cursos extras (nota > 7.0).
     */
    public boolean elegivelCursosExtras() {
        return Boolean.TRUE.equals(concluido) && nota != null && nota > 7.0;
    }
}
