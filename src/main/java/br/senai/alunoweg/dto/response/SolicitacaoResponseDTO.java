package br.senai.alunoweg.dto.response;

import br.senai.alunoweg.enums.StatusSolicitacao;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

// A conversão a partir da entidade fica no SolicitacaoMapper (MapStruct).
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
}
