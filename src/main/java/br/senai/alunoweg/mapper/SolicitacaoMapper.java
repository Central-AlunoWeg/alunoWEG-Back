package br.senai.alunoweg.mapper;

import br.senai.alunoweg.dto.response.SolicitacaoResponseDTO;
import br.senai.alunoweg.entity.Solicitacao;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

// A implementação (SolicitacaoMapperImpl) é gerada pelo MapStruct na compilação
// e registrada como bean do Spring por causa do componentModel = "spring".
@Mapper(componentModel = "spring")
public interface SolicitacaoMapper {

    // Campos com o mesmo nome (id, protocolo, descricao, dataOcorrido, horario,
    // status, criadoEm) são mapeados automaticamente; só os aninhados são declarados.
    @Mapping(target = "nomeAluno", source = "aluno.nome")
    @Mapping(target = "numeroCadastro", source = "aluno.numeroCadastro")
    @Mapping(target = "tipoSolicitacao", source = "tipoSolicitacao.nome")
    SolicitacaoResponseDTO toDTO(Solicitacao solicitacao);
}
