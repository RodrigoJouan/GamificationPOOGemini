package com.saramago.gamification.controller;

import com.saramago.gamification.dto.RecomendacaoDTO;
import com.saramago.gamification.gemini.GeminiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller da TAREFA BÔNUS - expõe a sugestão de trilha via Gemini.
 */
@RestController
@RequestMapping("/api/ia")
@Tag(name = "IA (Gemini)", description = "Sugestão inteligente de trilhas de aprendizagem")
public class RecomendacaoController {

    private final GeminiService geminiService;

    public RecomendacaoController(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    @PostMapping("/recomendar-trilha")
    @Operation(summary = "[BÔNUS] Gera trilha de aprendizagem com Gemini AI")
    public ResponseEntity<RecomendacaoDTO.Response> recomendar(
            @Valid @RequestBody RecomendacaoDTO.Request req) {
        return ResponseEntity.ok(geminiService.gerarTrilha(req));
    }
}
