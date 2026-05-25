package com.saramago.gamification.service;

import com.saramago.gamification.dto.AlunoResponseDTO;
import com.saramago.gamification.dto.ConclusaoCursoDTO;
import com.saramago.gamification.dto.MatriculaRequestDTO;
import com.saramago.gamification.entity.Aluno;
import com.saramago.gamification.entity.Curso;
import com.saramago.gamification.entity.Matricula;
import com.saramago.gamification.exception.RecursoNaoEncontradoException;
import com.saramago.gamification.exception.RegraNegocioException;
import com.saramago.gamification.repository.AlunoRepository;
import com.saramago.gamification.repository.MatriculaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Serviço-coração da Gamificação. Concentra as REGRAS DE NEGÓCIO do caso:
 *  1) Matrícula em curso.
 *  2) Conclusão com nota -> avalia direito a 3 cursos extras (média > 7.0).
 *  3) Ao concluir 12 cursos -> Promoção automática para Premium + 3 moedas.
 *  4) Vouchers e conversão de moedas (representada pelo atributo moedas).
 *
 * Camada Service (Clean Architecture): orquestra Entities + Repositories,
 * SEM expor detalhes de persistência ou HTTP.
 */
@Service
@Transactional
public class GamificacaoService {

    private static final int META_PROMOCAO_PREMIUM = 12;
    private static final double NOTA_MINIMA_BONUS = 7.0;
    private static final int CURSOS_EXTRAS_BONUS = 3;

    private final AlunoService alunoService;
    private final CursoService cursoService;
    private final MatriculaRepository matriculaRepository;
    private final AlunoRepository alunoRepository;

    public GamificacaoService(AlunoService alunoService,
                              CursoService cursoService,
                              MatriculaRepository matriculaRepository,
                              AlunoRepository alunoRepository) {
        this.alunoService = alunoService;
        this.cursoService = cursoService;
        this.matriculaRepository = matriculaRepository;
        this.alunoRepository = alunoRepository;
    }

    /**
     * Matricula um aluno em um curso.
     * Regra: aluno BÁSICO não pode acessar cursos PREMIUM.
     */
    public Matricula matricular(MatriculaRequestDTO dto) {
        Aluno aluno = alunoService.obter(dto.getAlunoId());
        Curso curso = cursoService.obter(dto.getCursoId());

        if (Boolean.TRUE.equals(curso.getPremium())
                && aluno.getPlano().name().equals("BASICO")) {
            throw new RegraNegocioException(
                    "Curso PREMIUM requer plano Premium. Aluno atual: BÁSICO");
        }

        Matricula matricula = Matricula.builder()
                .aluno(aluno)
                .curso(curso)
                .build();

        return matriculaRepository.save(matricula);
    }

    /**
     * Conclui um curso e aplica TODAS as regras de gamificação.
     */
    public AlunoResponseDTO concluirCurso(ConclusaoCursoDTO dto) {
        Matricula matricula = matriculaRepository.findById(dto.getMatriculaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Matrícula não encontrada: " + dto.getMatriculaId()));

        if (Boolean.TRUE.equals(matricula.getConcluido())) {
            throw new RegraNegocioException("Curso já concluído anteriormente");
        }

        // 1) Marca conclusão e nota
        matricula.setConcluido(true);
        matricula.setNota(dto.getNota());
        matriculaRepository.save(matricula);

        // 2) Atualiza contadores do aluno
        Aluno aluno = matricula.getAluno();
        aluno.setCursosConcluidos(aluno.getCursosConcluidos() + 1);

        // 3) Regra: nota > 7.0 -> +3 cursos extras
        if (matricula.elegivelCursosExtras()) {
            aluno.concederCursosExtras(CURSOS_EXTRAS_BONUS);
        }

        // 4) Regra: 12 cursos concluídos -> Premium + 3 moedas
        aluno.avaliarPromocaoPremium();

        return AlunoResponseDTO.fromEntity(alunoRepository.save(aluno));
    }

    /**
     * Registra atividade no fórum (tópico ou comentário útil).
     * @param tipo "TOPICO" ou "COMENTARIO"
     */
    public AlunoResponseDTO registrarAtividadeForum(Long alunoId, String tipo) {
        Aluno aluno = alunoService.obter(alunoId);
        if ("TOPICO".equalsIgnoreCase(tipo)) {
            aluno.setTopicosForum(aluno.getTopicosForum() + 1);
        } else if ("COMENTARIO".equalsIgnoreCase(tipo)) {
            aluno.setComentariosUteis(aluno.getComentariosUteis() + 1);
        } else {
            throw new RegraNegocioException(
                    "Tipo inválido. Use TOPICO ou COMENTARIO");
        }
        return AlunoResponseDTO.fromEntity(alunoRepository.save(aluno));
    }

    /**
     * Converte moedas em cursos extras (regra Premium).
     * 1 moeda = 1 curso extra.
     */
    public AlunoResponseDTO converterMoedasEmCursos(Long alunoId, int quantidadeMoedas) {
        if (quantidadeMoedas <= 0) {
            throw new RegraNegocioException("Quantidade deve ser positiva");
        }
        Aluno aluno = alunoService.obter(alunoId);
        if (aluno.getMoedas() < quantidadeMoedas) {
            throw new RegraNegocioException(
                    "Saldo insuficiente. Saldo atual: " + aluno.getMoedas());
        }
        aluno.setMoedas(aluno.getMoedas() - quantidadeMoedas);
        aluno.concederCursosExtras(quantidadeMoedas);
        return AlunoResponseDTO.fromEntity(alunoRepository.save(aluno));
    }
}
