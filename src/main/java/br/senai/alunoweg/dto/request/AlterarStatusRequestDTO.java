package br.senai.alunoweg.dto.request;

import br.senai.alunoweg.enums.StatusSolicitacao;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AlterarStatusRequestDTO(
        @NotNull(message = "O novo status é obrigatório.")
        StatusSolicitacao status,

        @Size(max = 5000, message = "A justificativa deve ter no máximo 5000 caracteres.")
        String justificativa
) {
}
