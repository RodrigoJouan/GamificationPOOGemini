package com.saramago.gamification.service;

import com.saramago.gamification.dto.CursoRequestDTO;
import com.saramago.gamification.dto.CursoResponseDTO;
import com.saramago.gamification.entity.Curso;
import com.saramago.gamification.exception.RecursoNaoEncontradoException;
import com.saramago.gamification.repository.CursoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CursoService {

    private final CursoRepository cursoRepository;

    public CursoService(CursoRepository cursoRepository) {
        this.cursoRepository = cursoRepository;
    }

    public CursoResponseDTO cadastrar(CursoRequestDTO request) {
        Curso curso = Curso.builder()
                .titulo(request.getTitulo())
                .descricao(request.getDescricao())
                .categoria(request.getCategoria())
                .cargaHoraria(request.getCargaHoraria())
                .premium(request.getPremium() != null ? request.getPremium() : false)
                .build();
        return CursoResponseDTO.fromEntity(cursoRepository.save(curso));
    }

    @Transactional(readOnly = true)
    public List<CursoResponseDTO> listarTodos() {
        return cursoRepository.findAll().stream()
                .map(CursoResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CursoResponseDTO> listarPorCategoria(String categoria) {
        return cursoRepository.findByCategoria(categoria).stream()
                .map(CursoResponseDTO::fromEntity)
                .toList();
    }

    public Curso obter(Long id) {
        return cursoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Curso não encontrado: " + id));
    }
}
