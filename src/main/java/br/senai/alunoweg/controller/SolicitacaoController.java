package br.senai.alunoweg.controller;

import br.senai.alunoweg.dto.request.SolicitacaoRequestDTO;
import br.senai.alunoweg.dto.response.SolicitacaoResponseDTO;
import br.senai.alunoweg.service.SolicitacaoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.data.domain.Sort.Direction.DESC;

@RestController
@RequestMapping("/api/v1/requests")
public class SolicitacaoController {

    private final SolicitacaoService solicitacaoService;

    public SolicitacaoController(SolicitacaoService solicitacaoService) {
        this.solicitacaoService = solicitacaoService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SolicitacaoResponseDTO> criar(
            @Valid @RequestPart("dados") SolicitacaoRequestDTO dados,
            @RequestHeader(value = "X-Aluno-Id", required = false) Long alunoId) {

        SolicitacaoResponseDTO resposta = solicitacaoService.criar(dados, alunoId);
        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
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
}
