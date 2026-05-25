package com.saramago.gamification.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CursoRequestDTO {

    @NotBlank
    @Size(min = 3, max = 150)
    private String titulo;

    @Size(max = 500)
    private String descricao;

    @NotBlank
    @Size(min = 2, max = 80)
    private String categoria;

    @Min(value = 1, message = "Carga horária mínima é 1 hora")
    private Integer cargaHoraria = 20;

    private Boolean premium = false;
}
