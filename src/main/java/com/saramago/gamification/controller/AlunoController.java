package com.saramago.gamification.controller;

import com.saramago.gamification.dto.AlunoRequestDTO;
import com.saramago.gamification.dto.AlunoResponseDTO;
import com.saramago.gamification.service.AlunoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/**
 * Controller REST de Alunos.
 *
 * Endpoints expostos (Integrante: Rodrigo Saramago):
 *   POST /api/alunos          -> Cadastra um novo aluno
 *   GET  /api/alunos          -> Lista todos
 *   GET  /api/alunos/{id}     -> Busca por id
 *   GET  /api/alunos/ranking  -> Ranking de fórum
 *   POST /api/alunos/premiar  -> Premia top do mês
 */
@RestController
@RequestMapping("/api/alunos")
@Tag(name = "Alunos", description = "Gestão de alunos e ranking de engajamento")
public class AlunoController {

    private final AlunoService alunoService;

    public AlunoController(AlunoService alunoService) {
        this.alunoService = alunoService;
    }

    // === ENDPOINT POST (obrigatório por integrante) ===
    @PostMapping
    @Operation(summary = "Cadastra um novo aluno (plano BÁSICO por padrão)")
    public ResponseEntity<AlunoResponseDTO> cadastrar(@Valid @RequestBody AlunoRequestDTO request) {
        AlunoResponseDTO criado = alunoService.cadastrar(request);
        return ResponseEntity
                .created(URI.create("/api/alunos/" + criado.getId()))
                .body(criado);
    }

    // === ENDPOINT GET (obrigatório por integrante) ===
    @GetMapping("/{id}")
    @Operation(summary = "Busca um aluno pelo identificador")
    public ResponseEntity<AlunoResponseDTO> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(alunoService.buscarPorId(id));
    }

    @GetMapping
    @Operation(summary = "Lista todos os alunos cadastrados")
    public ResponseEntity<List<AlunoResponseDTO>> listar() {
        return ResponseEntity.ok(alunoService.listarTodos());
    }

    @GetMapping("/ranking")
    @Operation(summary = "Ranking de alunos por engajamento no fórum")
    public ResponseEntity<List<AlunoResponseDTO>> ranking() {
        return ResponseEntity.ok(alunoService.rankingForum());
    }

    @PostMapping("/premiar-top-forum")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Premia o aluno do mês (maior engajamento no fórum) com 1 curso extra")
    public ResponseEntity<AlunoResponseDTO> premiarTop() {
        return ResponseEntity.ok(alunoService.premiarTopForum());
    }
}
