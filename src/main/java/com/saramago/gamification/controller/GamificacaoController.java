package com.saramago.gamification.controller;

import com.saramago.gamification.dto.AlunoResponseDTO;
import com.saramago.gamification.dto.ConclusaoCursoDTO;
import com.saramago.gamification.dto.MatriculaRequestDTO;
import com.saramago.gamification.entity.Matricula;
import com.saramago.gamification.service.GamificacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller que expõe os endpoints da GAMIFICAÇÃO.
 * Concentra as ações que disparam as regras do estudo de caso:
 *   - Matricular aluno em curso
 *   - Concluir curso (com nota)  -> aplica regras de bônus
 *   - Registrar atividade no fórum
 *   - Converter moedas em cursos extras
 */
@RestController
@RequestMapping("/api/gamificacao")
@Tag(name = "Gamificação",
     description = "Regras de gamificação: matrículas, conclusão, fórum e moedas")
public class GamificacaoController {

    private final GamificacaoService gamificacaoService;

    public GamificacaoController(GamificacaoService gamificacaoService) {
        this.gamificacaoService = gamificacaoService;
    }

    @PostMapping("/matriculas")
    @Operation(summary = "Matricula um aluno em um curso")
    public ResponseEntity<Long> matricular(@Valid @RequestBody MatriculaRequestDTO dto) {
        Matricula m = gamificacaoService.matricular(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(m.getId());
    }

    @PostMapping("/conclusoes")
    @Operation(summary = "Conclui curso com nota. Dispara regras: +3 cursos extras (nota>7) " +
            "e promoção Premium (12 cursos)")
    public ResponseEntity<AlunoResponseDTO> concluir(@Valid @RequestBody ConclusaoCursoDTO dto) {
        return ResponseEntity.ok(gamificacaoService.concluirCurso(dto));
    }

    @PostMapping("/forum/{alunoId}")
    @Operation(summary = "Registra atividade do aluno no fórum (TOPICO ou COMENTARIO)")
    public ResponseEntity<AlunoResponseDTO> registrarForum(
            @PathVariable Long alunoId,
            @RequestParam String tipo) {
        return ResponseEntity.ok(gamificacaoService.registrarAtividadeForum(alunoId, tipo));
    }

    @PostMapping("/moedas/converter/{alunoId}")
    @Operation(summary = "Converte moedas Premium em cursos extras (1 moeda = 1 curso)")
    public ResponseEntity<AlunoResponseDTO> converterMoedas(
            @PathVariable Long alunoId,
            @RequestParam int quantidade) {
        return ResponseEntity.ok(gamificacaoService.converterMoedasEmCursos(alunoId, quantidade));
    }
}
