package br.senai.alunoweg.controller;

import br.senai.alunoweg.dto.UsuarioRequest;
import br.senai.alunoweg.dto.UsuarioResponse;
import br.senai.alunoweg.enums.Perfil;
import br.senai.alunoweg.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import br.senai.alunoweg.dto.UsuarioAtualizacaoRequest;

import io.swagger.v3.oas.annotations.headers.Header;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @Operation(summary = "Cadastra Usuario",
            description = "Adiciona um novo usuario ao banco")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201",
                    description = "O usuario foi criado com sucesso",
                    headers = @Header(name = "location",
                            description = "A url do usuario foi criada com sucesso")),
            @ApiResponse(responseCode = "400",
                    description = "Erro na validação de dados inseridos pelo usuario")
    })
    @PostMapping
    public ResponseEntity<UsuarioResponse> cadastrar(@RequestBody @Valid UsuarioRequest request) {
        UsuarioResponse criado = usuarioService.cadastrar(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criado.id())
                .toUri();

        return ResponseEntity.created(location).body(criado);
    }

    @Operation(summary = "Lista os usuarios por nome")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",
                    description = "A lista foi retornada com sucesso")
    })
    @GetMapping
    public PagedModel<UsuarioResponse> listar(
            @RequestParam(required = false) String busca,
            @RequestParam(required = false) Perfil perfil,
            @PageableDefault(size = 20, sort = "nome") Pageable pageable) {
        return new PagedModel<>(usuarioService.listar(busca, perfil, pageable));
    }

    @Operation(summary = "Retorna usuario pelo id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",
                    description = "O usuario foi retornado com sucesso"),
            @ApiResponse(responseCode = "404",
                    description = "Não foi possivel encontrar o usuario")
    })
    @GetMapping("/{id}")
    public UsuarioResponse buscarPorId(@PathVariable Long id) {
        return usuarioService.buscarPorId(id);
    }


    @Operation(summary = "Edita um usuário")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",
                    description = "Usuário atualizado com sucesso"),
            @ApiResponse(responseCode = "400",
                    description = "Dados inválidos"),
            @ApiResponse(responseCode = "404",
                    description = "Usuário não encontrado"),
            @ApiResponse(responseCode = "409",
                    description = "Conflito de dados")
    })
    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponse> editar(
            @PathVariable Long id,
            @RequestBody @Valid UsuarioAtualizacaoRequest request) {

        return ResponseEntity.ok(usuarioService.editar(id, request));
    }


    @Operation(summary = "Inativa um usuário")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",
                    description = "Usuário inativado com sucesso"),
            @ApiResponse(responseCode = "404",
                    description = "Usuário não encontrado"),
            @ApiResponse(responseCode = "409",
                    description = "Usuário já está inativo")
    })
    @PatchMapping("/{id}/inativar")
    public ResponseEntity<UsuarioResponse> inativar(@PathVariable Long id) {

        return ResponseEntity.ok(usuarioService.inativar(id));
    }


    @Operation(summary = "Ativa um usuário")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",
                    description = "Usuário ativado com sucesso"),
            @ApiResponse(responseCode = "404",
                    description = "Usuário não encontrado"),
            @ApiResponse(responseCode = "409",
                    description = "Usuário já está ativo")
    })
    @PatchMapping("/{id}/ativar")
    public ResponseEntity<UsuarioResponse> ativar(
            @PathVariable Long id) {

        return ResponseEntity.ok(usuarioService.ativar(id));
    }


}
