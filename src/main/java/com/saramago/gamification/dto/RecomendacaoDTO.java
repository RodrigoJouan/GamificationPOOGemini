package com.saramago.gamification.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO usado na tarefa BÔNUS: integração com Gemini LLM.
 * Request: tema/perfil do aluno.
 * Response: trilha sugerida pela IA.
 */
public class RecomendacaoDTO {

    @Data
    public static class Request {
        @NotBlank(message = "Interesse é obrigatório")
        private String interesse;
        private String nivel; // iniciante / intermediário / avançado (opcional)
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private String interesse;
        private String trilhaSugerida;
        private String modelo;
    }
}
