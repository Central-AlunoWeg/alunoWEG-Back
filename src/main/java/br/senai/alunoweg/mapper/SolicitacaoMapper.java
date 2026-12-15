
package br.senai.alunoweg.mapper;

import br.senai.alunoweg.dto.response.SolicitacaoResponseDTO;
import br.senai.alunoweg.entity.Solicitacao;
import org.springframework.stereotype.Component;

@Component
public class SolicitacaoMapper {

    public SolicitacaoResponseDTO toDTO(Solicitacao solicitacao) {
        return new SolicitacaoResponseDTO(
                solicitacao.getId(),
                solicitacao.getProtocolo(),
                solicitacao.getAluno().getNome(),
                solicitacao.getAluno().getNumeroCadastro(),
                solicitacao.getTipoSolicitacao().getNome(),
                solicitacao.getDescricao(),
                solicitacao.getDataOcorrido(),
                solicitacao.getHorario(),
                solicitacao.getStatus(),
                solicitacao.getCriadoEm()
        );
    }
}
