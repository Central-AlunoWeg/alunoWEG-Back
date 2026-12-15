
package br.senai.alunoweg.mapper;

import br.senai.alunoweg.dto.response.TipoSolicitacaoResponseDTO;
import br.senai.alunoweg.entity.TipoSolicitacao;
import org.springframework.stereotype.Component;

@Component
public class TipoSolicitacaoMapper {

    public TipoSolicitacaoResponseDTO toDTO(TipoSolicitacao tipo) {
        return new TipoSolicitacaoResponseDTO(
                tipo.getId(),
                tipo.getNome(),
                tipo.getExigeDeclaracao(),
                tipo.getExigeHorario(),
                tipo.getMotivoObrigatorio()
        );
    }
}
