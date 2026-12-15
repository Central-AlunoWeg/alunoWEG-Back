package br.senai.alunoweg.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public record SolicitacaoRequestDTO(
        @NotNull(message = "O tipo de solicitação é obrigatório.")
        Long tipoSolicitacaoId,

        @NotNull(message = "A data do ocorrido é obrigatória.")
        LocalDate dataOcorrido,

        LocalTime horario,

        @Size(max = 5000, message = "A descrição deve ter no máximo 5000 caracteres.")
        String descricao
) {
}
