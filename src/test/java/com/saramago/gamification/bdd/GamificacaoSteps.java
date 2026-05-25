package com.saramago.gamification.bdd;

import com.saramago.gamification.dto.AlunoResponseDTO;
import com.saramago.gamification.dto.ConclusaoCursoDTO;
import com.saramago.gamification.entity.Aluno;
import com.saramago.gamification.entity.Curso;
import com.saramago.gamification.entity.Matricula;
import com.saramago.gamification.entity.PlanoAssinatura;
import com.saramago.gamification.repository.AlunoRepository;
import com.saramago.gamification.repository.CursoRepository;
import com.saramago.gamification.repository.MatriculaRepository;
import com.saramago.gamification.service.GamificacaoService;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.E;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Step Definitions BDD para o arquivo gamificacao.feature.
 * Usa o contexto Spring real (com H2) para testes ATDD end-to-end.
 */
@CucumberContextConfiguration
@SpringBootTest
public class GamificacaoSteps {

    @Autowired private AlunoRepository alunoRepository;
    @Autowired private CursoRepository cursoRepository;
    @Autowired private MatriculaRepository matriculaRepository;
    @Autowired private GamificacaoService gamificacaoService;

    private Aluno aluno;
    private Matricula matricula;
    private AlunoResponseDTO resposta;

    @Dado("um aluno cadastrado no plano {string}")
    public void alunoCadastrado(String plano) {
        aluno = alunoRepository.save(Aluno.builder()
                .nome("BDD Aluno")
                .email("bdd-" + System.nanoTime() + "@x.com")
                .plano(PlanoAssinatura.valueOf(plano))
                .build());
    }

    @Dado("um aluno cadastrado no plano {string} com {int} cursos concluídos")
    public void alunoComCursos(String plano, int qtd) {
        aluno = alunoRepository.save(Aluno.builder()
                .nome("BDD Aluno")
                .email("bdd-" + System.nanoTime() + "@x.com")
                .plano(PlanoAssinatura.valueOf(plano))
                .cursosConcluidos(qtd)
                .build());
    }

    @E("o aluno está matriculado em um curso {string}")
    public void alunoMatriculado(String titulo) {
        Curso curso = cursoRepository.save(Curso.builder()
                .titulo(titulo).categoria("BDD")
                .cargaHoraria(20).premium(false).build());
        matricula = matriculaRepository.save(Matricula.builder()
                .aluno(aluno).curso(curso).concluido(false).build());
    }

    @Quando("o aluno conclui o curso com nota {double}")
    public void concluirCurso(Double nota) {
        ConclusaoCursoDTO dto = new ConclusaoCursoDTO();
        dto.setMatriculaId(matricula.getId());
        dto.setNota(nota);
        resposta = gamificacaoService.concluirCurso(dto);
    }

    @Então("o aluno deve ter {int} curso concluído")
    public void verificarCursosConcluidos(int qtd) {
        assertThat(resposta.getCursosConcluidos()).isEqualTo(qtd);
    }

    @E("o aluno deve ter {int} cursos extras disponíveis")
    public void verificarCursosExtras(int qtd) {
        assertThat(resposta.getCursosExtrasDisponiveis()).isEqualTo(qtd);
    }

    @Então("o plano do aluno deve ser {string}")
    public void verificarPlano(String plano) {
        assertThat(resposta.getPlano().name()).isEqualTo(plano);
    }

    @E("o aluno deve ter {int} moedas")
    public void verificarMoedas(int qtd) {
        assertThat(resposta.getMoedas()).isEqualTo(qtd);
    }
}
