package com.saramago.gamification.controller;

import com.saramago.gamification.dto.CursoRequestDTO;
import com.saramago.gamification.dto.CursoResponseDTO;
import com.saramago.gamification.service.CursoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/cursos")
@Tag(name = "Cursos", description = "Catálogo de cursos da plataforma")
public class CursoController {

    private final CursoService cursoService;

    public CursoController(CursoService cursoService) {
        this.cursoService = cursoService;
    }

    @PostMapping
    @Operation(summary = "Cadastra um novo curso no catálogo")
    public ResponseEntity<CursoResponseDTO> cadastrar(@Valid @RequestBody CursoRequestDTO req) {
        CursoResponseDTO criado = cursoService.cadastrar(req);
        return ResponseEntity
                .created(URI.create("/api/cursos/" + criado.getId()))
                .body(criado);
    }

    @GetMapping
    @Operation(summary = "Lista todos os cursos (opcionalmente filtra por categoria)")
    public ResponseEntity<List<CursoResponseDTO>> listar(
            @RequestParam(required = false) String categoria) {
        if (categoria == null || categoria.isBlank()) {
            return ResponseEntity.ok(cursoService.listarTodos());
        }
        return ResponseEntity.ok(cursoService.listarPorCategoria(categoria));
    }
}
