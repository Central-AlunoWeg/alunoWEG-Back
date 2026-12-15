package br.senai.alunoweg.controller;

import br.senai.alunoweg.dto.response.TipoSolicitacaoResponseDTO;
import br.senai.alunoweg.service.TipoSolicitacaoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/request-types")
public class TipoSolicitacaoController {

    private final TipoSolicitacaoService tipoSolicitacaoService;

    public TipoSolicitacaoController(TipoSolicitacaoService tipoSolicitacaoService) {
        this.tipoSolicitacaoService = tipoSolicitacaoService;
    }

    @GetMapping
    public ResponseEntity<List<TipoSolicitacaoResponseDTO>> listarAtivos() {
        return ResponseEntity.ok(tipoSolicitacaoService.listarAtivos());
    }
}
