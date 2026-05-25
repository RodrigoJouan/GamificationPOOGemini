package com.saramago.gamification.service;

import com.saramago.gamification.dto.AlunoRequestDTO;
import com.saramago.gamification.dto.AlunoResponseDTO;
import com.saramago.gamification.entity.Aluno;
import com.saramago.gamification.exception.RecursoNaoEncontradoException;
import com.saramago.gamification.exception.RegraNegocioException;
import com.saramago.gamification.repository.AlunoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service de Aluno - orquestra regras de negócio e persistência.
 *
 * Princípios SOLID aplicados:
 *  - SRP: cuida apenas de operações sobre Aluno.
 *  - DIP: depende da abstração AlunoRepository, não de implementação.
 */
@Service
@Transactional
public class AlunoService {

    private final AlunoRepository alunoRepository;

    public AlunoService(AlunoRepository alunoRepository) {
        this.alunoRepository = alunoRepository;
    }

    /**
     * Cadastra um novo aluno na plataforma. Inicia com plano BÁSICO.
     */
    public AlunoResponseDTO cadastrar(AlunoRequestDTO request) {
        alunoRepository.findByEmail(request.getEmail()).ifPresent(a -> {
            throw new RegraNegocioException("E-mail já cadastrado: " + request.getEmail());
        });

        Aluno aluno = Aluno.builder()
                .nome(request.getNome())
                .email(request.getEmail())
                .build();

        return AlunoResponseDTO.fromEntity(alunoRepository.save(aluno));
    }

    @Transactional(readOnly = true)
    public AlunoResponseDTO buscarPorId(Long id) {
        Aluno aluno = obter(id);
        return AlunoResponseDTO.fromEntity(aluno);
    }

    @Transactional(readOnly = true)
    public List<AlunoResponseDTO> listarTodos() {
        return alunoRepository.findAll().stream()
                .map(AlunoResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AlunoResponseDTO> rankingForum() {
        return alunoRepository.findRankingForum().stream()
                .map(AlunoResponseDTO::fromEntity)
                .toList();
    }

    /**
     * Premia o aluno do mês (maior engajamento no fórum) com 1 curso extra.
     */
    public AlunoResponseDTO premiarTopForum() {
        List<Aluno> ranking = alunoRepository.findRankingForum();
        if (ranking.isEmpty()) {
            throw new RegraNegocioException("Nenhum aluno cadastrado para ranking");
        }
        Aluno top = ranking.get(0);
        top.concederCursosExtras(1);
        return AlunoResponseDTO.fromEntity(alunoRepository.save(top));
    }

    /**
     * Método auxiliar (usado pela MatriculaService).
     */
    public Aluno obter(Long id) {
        return alunoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aluno não encontrado: " + id));
    }
}
