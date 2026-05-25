package com.saramago.gamification.service;

import com.saramago.gamification.dto.AlunoRequestDTO;
import com.saramago.gamification.entity.Aluno;
import com.saramago.gamification.exception.RegraNegocioException;
import com.saramago.gamification.repository.AlunoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("AlunoService - Cadastro (TDD)")
class AlunoServiceTest {

    @Mock private AlunoRepository alunoRepository;

    @InjectMocks
    private AlunoService alunoService;

    @Test
    @DisplayName("Deve cadastrar aluno BÁSICO por padrão")
    void deveCadastrarAlunoComoBasico() {
        when(alunoRepository.findByEmail("a@b.com")).thenReturn(Optional.empty());
        when(alunoRepository.save(any(Aluno.class)))
                .thenAnswer(inv -> {
                    Aluno a = inv.getArgument(0);
                    a.setId(1L);
                    return a;
                });

        AlunoRequestDTO dto = new AlunoRequestDTO();
        dto.setNome("Rodrigo Saramago");
        dto.setEmail("a@b.com");

        var resp = alunoService.cadastrar(dto);

        assertThat(resp.getId()).isEqualTo(1L);
        assertThat(resp.getPlano().name()).isEqualTo("BASICO");
        assertThat(resp.getCursosConcluidos()).isZero();
    }

    @Test
    @DisplayName("Deve rejeitar cadastro com e-mail duplicado")
    void deveRejeitarEmailDuplicado() {
        when(alunoRepository.findByEmail("a@b.com"))
                .thenReturn(Optional.of(Aluno.builder().email("a@b.com").build()));

        AlunoRequestDTO dto = new AlunoRequestDTO();
        dto.setNome("Outro");
        dto.setEmail("a@b.com");

        assertThatThrownBy(() -> alunoService.cadastrar(dto))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("E-mail já cadastrado");
    }
}
