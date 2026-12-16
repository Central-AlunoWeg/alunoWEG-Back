package br.senai.alunoweg.service;

import br.senai.alunoweg.dto.response.TipoSolicitacaoResponseDTO;
import br.senai.alunoweg.mapper.TipoSolicitacaoMapper;
import br.senai.alunoweg.repository.TipoSolicitacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TipoSolicitacaoService {

    private final TipoSolicitacaoRepository tipoSolicitacaoRepository;
    private final TipoSolicitacaoMapper tipoSolicitacaoMapper;

    public TipoSolicitacaoService(TipoSolicitacaoRepository tipoSolicitacaoRepository, TipoSolicitacaoMapper tipoSolicitacaoMapper) {
        this.tipoSolicitacaoRepository = tipoSolicitacaoRepository;
        this.tipoSolicitacaoMapper = tipoSolicitacaoMapper;
    }

    @Transactional(readOnly = true)
    public List<TipoSolicitacaoResponseDTO> listarAtivos() {
        return tipoSolicitacaoRepository.findAllByAtivoTrueOrderByNomeAsc()
                .stream()
                .map(tipoSolicitacaoMapper::toDTO)
                .toList();
    }
    }

