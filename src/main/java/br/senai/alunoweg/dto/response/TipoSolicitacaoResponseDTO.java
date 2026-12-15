package br.senai.alunoweg.dto.response;

import br.senai.alunoweg.enums.ExigenciaDeclaracao;

public record TipoSolicitacaoResponseDTO(
        Long id,
        String nome,
        ExigenciaDeclaracao exigeDeclaracao,
        Boolean exigeHorario,
        Boolean motivoObrigatorio
) {
}
