package com.saramago.gamification.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * DTO usado para informar a conclusão de um curso e disparar
 * as regras de gamificação (cursos extras, promoção Premium, etc).
 */
@Data
public class ConclusaoCursoDTO {

    @NotNull(message = "ID da matrícula é obrigatório")
    private Long matriculaId;

    @NotNull(message = "Nota é obrigatória")
    @DecimalMin(value = "0.0", message = "Nota mínima é 0.0")
    @DecimalMax(value = "10.0", message = "Nota máxima é 10.0")
    private Double nota;
}
