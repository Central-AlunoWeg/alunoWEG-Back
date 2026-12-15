package br.senai.alunoweg.service;

import br.senai.alunoweg.dto.request.SolicitacaoRequestDTO;
import br.senai.alunoweg.dto.response.SolicitacaoResponseDTO;
import br.senai.alunoweg.entity.Aluno;
import br.senai.alunoweg.entity.HistoricoStatus;
import br.senai.alunoweg.entity.Solicitacao;
import br.senai.alunoweg.entity.TipoSolicitacao;
import br.senai.alunoweg.enums.StatusSolicitacao;
import br.senai.alunoweg.mapper.SolicitacaoMapper;
import br.senai.alunoweg.repository.HistoricoStatusRepository;
import br.senai.alunoweg.repository.SolicitacaoRepository;
import br.senai.alunoweg.repository.TipoSolicitacaoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

@Service
public class SolicitacaoService {

    private final SolicitacaoRepository solicitacaoRepository;
    private final TipoSolicitacaoRepository tipoSolicitacaoRepository;
    private final HistoricoStatusRepository historicoStatusRepository;
    private final AlunoLogadoService alunoLogadoService;
    private final ProtocoloService protocoloService;
    private final SolicitacaoMapper solicitacaoMapper;

    public SolicitacaoService(SolicitacaoRepository solicitacaoRepository,
                              TipoSolicitacaoRepository tipoSolicitacaoRepository,
                              HistoricoStatusRepository historicoStatusRepository,
                              AlunoLogadoService alunoLogadoService,
                              ProtocoloService protocoloService,
                              SolicitacaoMapper solicitacaoMapper) {
        this.solicitacaoRepository = solicitacaoRepository;
        this.tipoSolicitacaoRepository = tipoSolicitacaoRepository;
        this.historicoStatusRepository = historicoStatusRepository;
        this.alunoLogadoService = alunoLogadoService;
        this.protocoloService = protocoloService;
        this.solicitacaoMapper = solicitacaoMapper;
    }

    @Transactional
    public SolicitacaoResponseDTO criar(SolicitacaoRequestDTO dados, Long alunoId) {
        Aluno aluno = alunoLogadoService.buscarAluno(alunoId);

        TipoSolicitacao tipo = tipoSolicitacaoRepository.findByIdAndAtivoTrue(dados.tipoSolicitacaoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Tipo de solicitação inexistente ou inativo."));

        validarDados(dados, tipo);

        Solicitacao solicitacao = new Solicitacao();
        solicitacao.setProtocolo(protocoloService.gerarProtocolo());
        solicitacao.setAluno(aluno);
        solicitacao.setTipoSolicitacao(tipo);
        solicitacao.setDescricao(dados.descricao() == null ? null : dados.descricao().trim());
        solicitacao.setDataOcorrido(dados.dataOcorrido());
        solicitacao.setHorario(dados.horario());
        solicitacao.setStatus(StatusSolicitacao.ENVIADA);

        solicitacao = solicitacaoRepository.save(solicitacao);

        HistoricoStatus historico = new HistoricoStatus();
        historico.setSolicitacao(solicitacao);
        historico.setStatusAnterior(null);
        historico.setStatusNovo(StatusSolicitacao.ENVIADA);
        historico.setJustificativa(null);
        historico.setAlteradoPor(aluno);
        historicoStatusRepository.save(historico);

        return solicitacaoMapper.toDTO(solicitacao);
    }

    @Transactional(readOnly = true)
    public Page<SolicitacaoResponseDTO> listarDoAluno(Long alunoId, Pageable pageable) {
        Aluno aluno = alunoLogadoService.buscarAluno(alunoId);

        Pageable paginacao = PageRequest.of(
                pageable.getPageNumber(),
                Math.min(pageable.getPageSize(), 50),
                Sort.by(Sort.Direction.DESC, "criadoEm")
        );

        return solicitacaoRepository.findAllByAluno_IdOrderByCriadoEmDesc(aluno.getId(), paginacao)
                .map(solicitacaoMapper::toDTO);
    }

    private void validarDados(SolicitacaoRequestDTO dados, TipoSolicitacao tipo) {
        if (dados.dataOcorrido().isAfter(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A data do ocorrido não pode ser futura.");
        }

        if (Boolean.TRUE.equals(tipo.getExigeHorario()) && dados.horario() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "O horário é obrigatório para este tipo de solicitação.");
        }

        if (!Boolean.TRUE.equals(tipo.getExigeHorario()) && dados.horario() != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Este tipo de solicitação não utiliza horário.");
        }

        if (Boolean.TRUE.equals(tipo.getMotivoObrigatorio())
                && (dados.descricao() == null || dados.descricao().isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A descrição do motivo é obrigatória para este tipo de solicitação.");
        }
    }
}
