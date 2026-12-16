package br.senai.alunoweg.mapper;

import br.senai.alunoweg.dto.response.SolicitacaoResponseDTO;
import br.senai.alunoweg.dto.response.TipoSolicitacaoResponseDTO;
import br.senai.alunoweg.entity.Aluno;
import br.senai.alunoweg.entity.Solicitacao;
import br.senai.alunoweg.entity.TipoSolicitacao;
import br.senai.alunoweg.enums.ExigenciaDeclaracao;
import br.senai.alunoweg.enums.StatusSolicitacao;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;

// Garante que as implementações geradas pelo MapStruct mapeiam todos os campos.
class SolicitacaoMapperTest {

    private final SolicitacaoMapper solicitacaoMapper = new SolicitacaoMapperImpl();
    private final TipoSolicitacaoMapper tipoMapper = new TipoSolicitacaoMapperImpl();

    @Test
    void mapeiaSolicitacaoComCamposAninhados() {
        Aluno aluno = new Aluno();
        aluno.setNome("Maria");
        aluno.setNumeroCadastro("000123");

        TipoSolicitacao tipo = new TipoSolicitacao();
        tipo.setNome("Atestado");

        Solicitacao s = new Solicitacao();
        s.setId(5L);
        s.setProtocolo("2026-000005");
        s.setAluno(aluno);
        s.setTipoSolicitacao(tipo);
        s.setDescricao("Consulta médica");
        s.setDataOcorrido(LocalDate.of(2026, 12, 1));
        s.setHorario(LocalTime.of(8, 30));
        s.setStatus(StatusSolicitacao.ENVIADA);

        SolicitacaoResponseDTO dto = solicitacaoMapper.toDTO(s);

        assertThat(dto.id()).isEqualTo(5L);
        assertThat(dto.protocolo()).isEqualTo("2026-000005");
        assertThat(dto.nomeAluno()).isEqualTo("Maria");
        assertThat(dto.numeroCadastro()).isEqualTo("000123");
        assertThat(dto.tipoSolicitacao()).isEqualTo("Atestado");
        assertThat(dto.descricao()).isEqualTo("Consulta médica");
        assertThat(dto.dataOcorrido()).isEqualTo(LocalDate.of(2026, 12, 1));
        assertThat(dto.horario()).isEqualTo(LocalTime.of(8, 30));
        assertThat(dto.status()).isEqualTo(StatusSolicitacao.ENVIADA);
    }

    @Test
    void mapeiaTipoSolicitacao() {
        TipoSolicitacao tipo = new TipoSolicitacao();
        tipo.setId(3L);
        tipo.setNome("Atraso");
        tipo.setExigeDeclaracao(ExigenciaDeclaracao.OPCIONAL);
        tipo.setExigeHorario(true);
        tipo.setMotivoObrigatorio(true);

        TipoSolicitacaoResponseDTO dto = tipoMapper.toDTO(tipo);

        assertThat(dto).isEqualTo(new TipoSolicitacaoResponseDTO(3L, "Atraso",
                ExigenciaDeclaracao.OPCIONAL, true, true));
    }

    @Test
    void entidadeNulaViraNulo() {
        assertThat(solicitacaoMapper.toDTO(null)).isNull();
    }
}
