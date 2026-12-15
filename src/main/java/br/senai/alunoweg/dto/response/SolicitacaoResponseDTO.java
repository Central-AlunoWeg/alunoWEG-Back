package br.senai.alunoweg.dto.response;

import br.senai.alunoweg.entity.Aluno;
import br.senai.alunoweg.entity.Solicitacao;
import br.senai.alunoweg.enums.StatusSolicitacao;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record SolicitacaoResponseDTO(
        Long id,
        String protocolo,
        String nomeAluno,
        String numeroCadastro,
        String tipoSolicitacao,
        String descricao,
        LocalDate dataOcorrido,
        LocalTime horario,
        StatusSolicitacao status,
        LocalDateTime criadoEm
) {
    public static SolicitacaoResponseDTO fromEntity(Solicitacao solicitacao) {
        Aluno aluno = solicitacao.getAluno();

        return new SolicitacaoResponseDTO(
                solicitacao.getId(),
                solicitacao.getProtocolo(),
                aluno.getNome(),
                aluno.getNumeroCadastro(),
                solicitacao.getTipoSolicitacao().getNome(),
                solicitacao.getDescricao(),
                solicitacao.getDataOcorrido(),
                solicitacao.getHorario(),
                solicitacao.getStatus(),
                solicitacao.getCriadoEm()
        );
    }
}
