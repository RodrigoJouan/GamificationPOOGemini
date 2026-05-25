package com.saramago.gamification.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidade Aluno - representa um usuário da plataforma de cursos.
 * Encapsula os atributos de gamificação (cursos concluídos, moedas, plano).
 *
 * Princípios POO aplicados:
 *  - Encapsulamento: atributos privados acessados via getters/setters (Lombok).
 *  - Responsabilidade Única: somente dados e comportamentos do aluno.
 */
@Entity
@Table(name = "alunos")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Aluno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private PlanoAssinatura plano = PlanoAssinatura.BASICO;

    @Column(nullable = false)
    @Builder.Default
    private Integer cursosConcluidos = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer cursosExtrasDisponiveis = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer moedas = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer topicosForum = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer comentariosUteis = 0;

    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime dataCadastro = LocalDateTime.now();

    @OneToMany(mappedBy = "aluno", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Matricula> matriculas = new ArrayList<>();

    /**
     * Comportamento de domínio:
     * Promove o aluno para Premium quando atingir 12 cursos concluídos.
     * Esta é uma regra de negócio encapsulada na entidade (Rich Domain Model).
     */
    public void avaliarPromocaoPremium() {
        if (this.cursosConcluidos >= 12 && this.plano == PlanoAssinatura.BASICO) {
            this.plano = PlanoAssinatura.PREMIUM;
            this.moedas += 3; // bônus ao alcançar Premium
        }
    }

    /**
     * Acrescenta cursos extras desbloqueados por boa performance (média > 7.0).
     */
    public void concederCursosExtras(int quantidade) {
        if (quantidade > 0) {
            this.cursosExtrasDisponiveis += quantidade;
        }
    }
}
