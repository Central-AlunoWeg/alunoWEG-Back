package br.senai.alunoweg.controller;

import br.senai.alunoweg.dto.request.AlterarStatusRequestDTO;
import br.senai.alunoweg.dto.request.SolicitacaoRequestDTO;
import br.senai.alunoweg.dto.response.SolicitacaoResponseDTO;
import br.senai.alunoweg.service.SolicitacaoService;
import br.senai.alunoweg.service.TransicaoStatusService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.data.domain.Sort.Direction.DESC;

@RestController
@RequestMapping("/api/v1/requests")
public class SolicitacaoController {

    private final SolicitacaoService solicitacaoService;
    private final TransicaoStatusService transicaoStatusService;

    public SolicitacaoController(SolicitacaoService solicitacaoService,
                                 TransicaoStatusService transicaoStatusService) {
        this.solicitacaoService = solicitacaoService;
        this.transicaoStatusService = transicaoStatusService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SolicitacaoResponseDTO> criar(
            @Valid @RequestBody SolicitacaoRequestDTO dados,
            @RequestHeader(value = "X-Aluno-Id", required = false) Long alunoId) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(solicitacaoService.criar(dados, alunoId));
    }

    @GetMapping("/me")
    public ResponseEntity<Page<SolicitacaoResponseDTO>> listarMinhasSolicitacoes(
            @RequestHeader(value = "X-Aluno-Id", required = false) Long alunoId,
            @PageableDefault(size = 10, sort = "criadoEm", direction = DESC) Pageable pageable) {

        if (pageable.getPageSize() > 50) {
            pageable = org.springframework.data.domain.PageRequest.of(
                    pageable.getPageNumber(), 50, pageable.getSort());
        }

        return ResponseEntity.ok(solicitacaoService.listarDoAluno(alunoId, pageable));
    }

    // Transição inválida -> 409 com mensagem (RegrasTransicaoStatus).
    @PatchMapping(value = "/{id}/status", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SolicitacaoResponseDTO> alterarStatus(
            @PathVariable Long id,
            @Valid @RequestBody AlterarStatusRequestDTO dados,
            @RequestHeader(value = "X-Usuario-Id", required = false) Long usuarioId) {

        return ResponseEntity.ok(transicaoStatusService.alterarStatus(id, dados, usuarioId));
    }


    @PatchMapping("/{id}/cancel")
    public ResponseEntity<SolicitacaoResponseDTO> cancelar(
            @PathVariable Long id,
            @RequestHeader(value = "X-Aluno-Id", required = false) Long alunoId) {

        return ResponseEntity.ok(solicitacaoService.cancelar(id, alunoId));
    }
}
