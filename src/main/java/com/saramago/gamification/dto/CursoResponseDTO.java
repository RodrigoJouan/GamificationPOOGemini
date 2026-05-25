package com.saramago.gamification.dto;

import com.saramago.gamification.entity.Curso;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CursoResponseDTO {
    private Long id;
    private String titulo;
    private String descricao;
    private String categoria;
    private Integer cargaHoraria;
    private Boolean premium;

    public static CursoResponseDTO fromEntity(Curso curso) {
        return CursoResponseDTO.builder()
                .id(curso.getId())
                .titulo(curso.getTitulo())
                .descricao(curso.getDescricao())
                .categoria(curso.getCategoria())
                .cargaHoraria(curso.getCargaHoraria())
                .premium(curso.getPremium())
                .build();
    }
}
