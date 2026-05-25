package com.saramago.gamification.service;

import com.saramago.gamification.dto.ConclusaoCursoDTO;
import com.saramago.gamification.entity.Aluno;
import com.saramago.gamification.entity.Curso;
import com.saramago.gamification.entity.Matricula;
import com.saramago.gamification.entity.PlanoAssinatura;
import com.saramago.gamification.repository.AlunoRepository;
import com.saramago.gamification.repository.MatriculaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * TESTES UNITÁRIOS - TDD aplicado às regras de gamificação.
 *
 * Padrão AAA (Arrange / Act / Assert) com Mockito.
 * Cobre:
 *  - Conclusão com nota > 7.0 -> +3 cursos extras
 *  - Conclusão de 12º curso -> Promoção Premium + 3 moedas
 *  - Conclusão com nota baixa -> SEM bônus
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("GamificacaoService - Regras de Negócio (TDD)")
class GamificacaoServiceTest {

    @Mock private AlunoService alunoService;
    @Mock private CursoService cursoService;
    @Mock private MatriculaRepository matriculaRepository;
    @Mock private AlunoRepository alunoRepository;

    @InjectMocks
    private GamificacaoService gamificacaoService;

    private Aluno aluno;
    private Curso curso;
    private Matricula matricula;

    @BeforeEach
    void setup() {
        aluno = Aluno.builder()
                .id(1L).nome("Rodrigo").email("r@x.com")
                .plano(PlanoAssinatura.BASICO)
                .cursosConcluidos(0).cursosExtrasDisponiveis(0)
                .moedas(0).topicosForum(0).comentariosUteis(0)
                .build();
        curso = Curso.builder().id(10L).titulo("Java").categoria("Prog")
                .cargaHoraria(20).premium(false).build();
        matricula = Matricula.builder()
                .id(100L).aluno(aluno).curso(curso).concluido(false).build();
    }

    @Test
    @DisplayName("RN-01: Nota > 7.0 concede +3 cursos extras")
    void deveConcederCursosExtrasQuandoNotaAcimaDe7() {
        when(matriculaRepository.findById(100L)).thenReturn(Optional.of(matricula));
        when(matriculaRepository.save(any())).thenReturn(matricula);
        when(alunoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ConclusaoCursoDTO dto = new ConclusaoCursoDTO();
        dto.setMatriculaId(100L);
        dto.setNota(8.5);

        var resp = gamificacaoService.concluirCurso(dto);

        assertThat(resp.getCursosExtrasDisponiveis()).isEqualTo(3);
        assertThat(resp.getCursosConcluidos()).isEqualTo(1);
    }

    @Test
    @DisplayName("RN-02: Nota <= 7.0 NÃO concede cursos extras")
    void naoDeveConcederCursosExtrasQuandoNotaBaixa() {
        when(matriculaRepository.findById(100L)).thenReturn(Optional.of(matricula));
        when(matriculaRepository.save(any())).thenReturn(matricula);
        when(alunoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ConclusaoCursoDTO dto = new ConclusaoCursoDTO();
        dto.setMatriculaId(100L);
        dto.setNota(6.5);

        var resp = gamificacaoService.concluirCurso(dto);

        assertThat(resp.getCursosExtrasDisponiveis()).isZero();
        assertThat(resp.getCursosConcluidos()).isEqualTo(1);
    }

    @Test
    @DisplayName("RN-03: 12º curso concluído promove aluno para PREMIUM + 3 moedas")
    void devePromoverParaPremiumNoDecimoSegundoCurso() {
        aluno.setCursosConcluidos(11); // já tem 11
        when(matriculaRepository.findById(100L)).thenReturn(Optional.of(matricula));
        when(matriculaRepository.save(any())).thenReturn(matricula);
        when(alunoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ConclusaoCursoDTO dto = new ConclusaoCursoDTO();
        dto.setMatriculaId(100L);
        dto.setNota(9.0);

        var resp = gamificacaoService.concluirCurso(dto);

        assertThat(resp.getCursosConcluidos()).isEqualTo(12);
        assertThat(resp.getPlano()).isEqualTo(PlanoAssinatura.PREMIUM);
        assertThat(resp.getMoedas()).isEqualTo(3);
        assertThat(resp.getCursosExtrasDisponiveis()).isEqualTo(3); // nota 9 -> +3
    }

    @Test
    @DisplayName("RN-04: Aluno Premium NÃO é promovido novamente (sem moedas duplicadas)")
    void naoDevePromoverAlunoJaPremium() {
        aluno.setCursosConcluidos(15);
        aluno.setPlano(PlanoAssinatura.PREMIUM);
        aluno.setMoedas(3);
        when(matriculaRepository.findById(100L)).thenReturn(Optional.of(matricula));
        when(matriculaRepository.save(any())).thenReturn(matricula);
        when(alunoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ConclusaoCursoDTO dto = new ConclusaoCursoDTO();
        dto.setMatriculaId(100L);
        dto.setNota(8.0);

        var resp = gamificacaoService.concluirCurso(dto);

        assertThat(resp.getPlano()).isEqualTo(PlanoAssinatura.PREMIUM);
        assertThat(resp.getMoedas()).isEqualTo(3); // continua 3, não soma de novo
    }
}
