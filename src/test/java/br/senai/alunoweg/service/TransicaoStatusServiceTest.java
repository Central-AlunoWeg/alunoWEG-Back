package br.senai.alunoweg.service;

import br.senai.alunoweg.dto.request.AlterarStatusRequestDTO;
import br.senai.alunoweg.entity.Aluno;
import br.senai.alunoweg.entity.Atendente;
import br.senai.alunoweg.entity.HistoricoStatus;
import br.senai.alunoweg.entity.Solicitacao;
import br.senai.alunoweg.entity.TipoSolicitacao;
import br.senai.alunoweg.enums.StatusSolicitacao;
import br.senai.alunoweg.exception.TransicaoStatusInvalidaException;
import br.senai.alunoweg.mapper.SolicitacaoMapperImpl;
import br.senai.alunoweg.repository.HistoricoStatusRepository;
import br.senai.alunoweg.repository.SolicitacaoRepository;
import br.senai.alunoweg.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static br.senai.alunoweg.enums.StatusSolicitacao.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TransicaoStatusServiceTest {

    private SolicitacaoRepository solicitacaoRepository;
    private HistoricoStatusRepository historicoStatusRepository;
    private UsuarioRepository usuarioRepository;
    private TransicaoStatusService service;

    private Atendente atendente;
    private Aluno aluno;

    @BeforeEach
    void setUp() {
        solicitacaoRepository = mock(SolicitacaoRepository.class);
        historicoStatusRepository = mock(HistoricoStatusRepository.class);
        usuarioRepository = mock(UsuarioRepository.class);
        service = new TransicaoStatusService(solicitacaoRepository, historicoStatusRepository,
                usuarioRepository, new SolicitacaoMapperImpl());

        atendente = new Atendente();
        atendente.setId(10L);
        atendente.setNome("Atendente");

        aluno = new Aluno();
        aluno.setId(20L);
        aluno.setNome("Aluno");
        aluno.setNumeroCadastro("000123");

        when(usuarioRepository.findByIdAndAtivoTrue(10L)).thenReturn(Optional.of(atendente));
        when(usuarioRepository.findByIdAndAtivoTrue(20L)).thenReturn(Optional.of(aluno));
    }

    private Solicitacao solicitacaoCom(StatusSolicitacao status) {
        TipoSolicitacao tipo = new TipoSolicitacao();
        tipo.setNome("Atestado");

        Solicitacao s = new Solicitacao();
        s.setId(1L);
        s.setProtocolo("2026-000001");
        s.setAluno(aluno);
        s.setTipoSolicitacao(tipo);
        s.setStatus(status);
        when(solicitacaoRepository.findById(1L)).thenReturn(Optional.of(s));
        return s;
    }

    @Test
    void transicaoValidaAtualizaStatusEGravaHistoricoCompleto() {
        Solicitacao s = solicitacaoCom(EM_ANALISE);

        var resposta = service.alterarStatus(1L,
                new AlterarStatusRequestDTO(RECUSADA, "  Documento ilegível.  "), 10L);

        assertThat(resposta.status()).isEqualTo(RECUSADA);
        assertThat(s.getStatus()).isEqualTo(RECUSADA);
        assertThat(s.getJustificativa()).isEqualTo("Documento ilegível.");
        assertThat(s.getResponsavel()).isSameAs(atendente);
        verify(solicitacaoRepository).save(s);

        ArgumentCaptor<HistoricoStatus> captor = ArgumentCaptor.forClass(HistoricoStatus.class);
        verify(historicoStatusRepository).save(captor.capture());
        HistoricoStatus historico = captor.getValue();
        assertThat(historico.getSolicitacao()).isSameAs(s);
        assertThat(historico.getStatusAnterior()).isEqualTo(EM_ANALISE);
        assertThat(historico.getStatusNovo()).isEqualTo(RECUSADA);
        assertThat(historico.getAlteradoPor()).isSameAs(atendente);
        assertThat(historico.getJustificativa()).isEqualTo("Documento ilegível.");
    }

    @Test
    void transicaoInvalidaRetorna409ENaoAlteraNada() {
        Solicitacao s = solicitacaoCom(APROVADA);

        assertThatThrownBy(() -> service.alterarStatus(1L, new AlterarStatusRequestDTO(EM_ANALISE, null), 10L))
                .isInstanceOf(TransicaoStatusInvalidaException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);

        assertThat(s.getStatus()).isEqualTo(APROVADA);
        verify(solicitacaoRepository, never()).save(any());
        verifyNoInteractions(historicoStatusRepository);
    }

    @Test
    void cancelamentoPeloAlunoNaoTrocaResponsavel() {
        Solicitacao s = solicitacaoCom(ENVIADA);

        service.alterarStatus(1L, new AlterarStatusRequestDTO(CANCELADA, null), 20L);

        assertThat(s.getStatus()).isEqualTo(CANCELADA);
        assertThat(s.getResponsavel()).isNull();
        verify(historicoStatusRepository).save(any(HistoricoStatus.class));
    }

    @Test
    void solicitacaoInexistenteRetorna404() {
        when(solicitacaoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.alterarStatus(99L, new AlterarStatusRequestDTO(EM_ANALISE, null), 10L))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void semAutorRetorna400() {
        assertThatThrownBy(() -> service.alterarStatus(1L, new AlterarStatusRequestDTO(EM_ANALISE, null), null))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void registroDeCriacaoTemStatusAnteriorNulo() {
        Solicitacao s = solicitacaoCom(ENVIADA);

        service.registrarCriacao(s, aluno);

        ArgumentCaptor<HistoricoStatus> captor = ArgumentCaptor.forClass(HistoricoStatus.class);
        verify(historicoStatusRepository).save(captor.capture());
        assertThat(captor.getValue().getStatusAnterior()).isNull();
        assertThat(captor.getValue().getStatusNovo()).isEqualTo(ENVIADA);
        assertThat(captor.getValue().getAlteradoPor()).isSameAs(aluno);
    }
}
