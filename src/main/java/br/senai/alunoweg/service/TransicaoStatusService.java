package br.senai.alunoweg.service;

import br.senai.alunoweg.dto.request.AlterarStatusRequestDTO;
import br.senai.alunoweg.dto.response.SolicitacaoResponseDTO;
import br.senai.alunoweg.entity.Aluno;
import br.senai.alunoweg.entity.HistoricoStatus;
import br.senai.alunoweg.entity.Solicitacao;
import br.senai.alunoweg.entity.Usuario;
import br.senai.alunoweg.enums.StatusSolicitacao;
import br.senai.alunoweg.mapper.SolicitacaoMapper;
import br.senai.alunoweg.repository.HistoricoStatusRepository;
import br.senai.alunoweg.repository.SolicitacaoRepository;
import br.senai.alunoweg.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Serviço de transição de status (RF005B): valida a mudança pela tabela de
 * {@link RegrasTransicaoStatus} e grava cada mudança no histórico.
 */
@Service
public class TransicaoStatusService {

    private final SolicitacaoRepository solicitacaoRepository;
    private final HistoricoStatusRepository historicoStatusRepository;
    private final UsuarioRepository usuarioRepository;
    private final SolicitacaoMapper solicitacaoMapper;

    public TransicaoStatusService(SolicitacaoRepository solicitacaoRepository,
                                  HistoricoStatusRepository historicoStatusRepository,
                                  UsuarioRepository usuarioRepository,
                                  SolicitacaoMapper solicitacaoMapper) {
        this.solicitacaoRepository = solicitacaoRepository;
        this.historicoStatusRepository = historicoStatusRepository;
        this.usuarioRepository = usuarioRepository;
        this.solicitacaoMapper = solicitacaoMapper;
    }

    @Transactional
    public SolicitacaoResponseDTO alterarStatus(Long solicitacaoId, AlterarStatusRequestDTO dados, Long usuarioId) {
        Usuario autor = buscarUsuario(usuarioId);

        Solicitacao solicitacao = solicitacaoRepository.findById(solicitacaoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Solicitação não encontrada."));

        transitar(solicitacao, dados.status(), dados.justificativa(), autor);

        return solicitacaoMapper.toDTO(solicitacao);
    }

    /**
     * Aplica a transição na solicitação e registra no histórico.
     * Lança 409 se a transição não for permitida (nada é alterado nesse caso).
     */
    @Transactional
    public void transitar(Solicitacao solicitacao, StatusSolicitacao novoStatus, String justificativa, Usuario autor) {
        StatusSolicitacao statusAnterior = solicitacao.getStatus();
        RegrasTransicaoStatus.validar(statusAnterior, novoStatus);

        String justificativaLimpa = limpar(justificativa);

        solicitacao.setStatus(novoStatus);
        solicitacao.setJustificativa(justificativaLimpa);
        // Aluno só cancela; quem decide (atendente/administrador) passa a ser o responsável.
        if (!(autor instanceof Aluno)) {
            solicitacao.setResponsavel(autor);
        }
        solicitacaoRepository.save(solicitacao);

        registrarHistorico(solicitacao, statusAnterior, novoStatus, justificativaLimpa, autor);
    }

    /** Registro inicial (criação da solicitação): status anterior nulo. */
    @Transactional
    public void registrarCriacao(Solicitacao solicitacao, Usuario autor) {
        registrarHistorico(solicitacao, null, solicitacao.getStatus(), null, autor);
    }

    private void registrarHistorico(Solicitacao solicitacao,
                                    StatusSolicitacao statusAnterior,
                                    StatusSolicitacao statusNovo,
                                    String justificativa,
                                    Usuario autor) {
        HistoricoStatus historico = new HistoricoStatus();
        historico.setSolicitacao(solicitacao);
        historico.setStatusAnterior(statusAnterior);
        historico.setStatusNovo(statusNovo);
        historico.setJustificativa(justificativa);
        historico.setAlteradoPor(autor);
        // dataAlteracao é preenchida pelo @CreationTimestamp.
        historicoStatusRepository.save(historico);
    }

    private Usuario buscarUsuario(Long usuarioId) {
        if (usuarioId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Informe o cabeçalho X-Usuario-Id para identificar o autor da alteração durante o desenvolvimento.");
        }
        return usuarioRepository.findByIdAndAtivoTrue(usuarioId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Usuário não encontrado ou inativo."));
    }

    private static String limpar(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        return texto.trim();
    }
}
