package br.senai.alunoweg.mapper;

import br.senai.alunoweg.dto.response.TipoSolicitacaoResponseDTO;
import br.senai.alunoweg.entity.TipoSolicitacao;
import org.mapstruct.Mapper;

// Todos os campos do DTO têm o mesmo nome na entidade: nenhum @Mapping é necessário.
@Mapper(componentModel = "spring")
public interface TipoSolicitacaoMapper {

    TipoSolicitacaoResponseDTO toDTO(TipoSolicitacao tipo);
}
