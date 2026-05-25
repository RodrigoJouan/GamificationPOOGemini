package com.saramago.gamification.dto;

import com.saramago.gamification.entity.Aluno;
import com.saramago.gamification.entity.PlanoAssinatura;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de resposta - expõe apenas os dados que o cliente deve ver.
 * Desacopla a representação externa da entidade JPA.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlunoResponseDTO {

    private Long id;
    private String nome;
    private String email;
    private PlanoAssinatura plano;
    private Integer cursosConcluidos;
    private Integer cursosExtrasDisponiveis;
    private Integer moedas;
    private Integer topicosForum;
    private Integer comentariosUteis;

    /**
     * Factory method para conversão Entity -> DTO.
     */
    public static AlunoResponseDTO fromEntity(Aluno aluno) {
        return AlunoResponseDTO.builder()
                .id(aluno.getId())
                .nome(aluno.getNome())
                .email(aluno.getEmail())
                .plano(aluno.getPlano())
                .cursosConcluidos(aluno.getCursosConcluidos())
                .cursosExtrasDisponiveis(aluno.getCursosExtrasDisponiveis())
                .moedas(aluno.getMoedas())
                .topicosForum(aluno.getTopicosForum())
                .comentariosUteis(aluno.getComentariosUteis())
                .build();
    }
}
