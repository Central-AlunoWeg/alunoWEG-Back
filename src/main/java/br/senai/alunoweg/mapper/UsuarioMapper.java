package br.senai.alunoweg.mapper;

import br.senai.alunoweg.dto.UsuarioRequest;
import br.senai.alunoweg.dto.UsuarioResponse;
import br.senai.alunoweg.entity.*;
import br.senai.alunoweg.enums.Perfil;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {

    @Mapping(target = "perfil", expression = "java(perfilDe(usuario))")
    @Mapping(target = "matricula", expression = "java(matriculaDe(usuario))")
    @Mapping(target = "turmaId", expression = "java(turmaIdDe(usuario))")
    UsuarioResponse toResponse(Usuario usuario);

    default Usuario toEntity(UsuarioRequest request, String senhaHash, Turma turma) {

        return switch (request.perfil()) {

            case ALUNO -> Aluno.builder()
                    .nome(request.nome())
                    .numeroCadastro(request.numeroCadastro())
                    .cpf(request.cpf())
                    .email(request.email())
                    .senhaHash(senhaHash)
                    .dataNascimento(request.dataNascimento())
                    .matricula(request.matricula())
                    .turma(turma)
                    .build();

            case ATENDENTE -> Atendente.builder()
                    .nome(request.nome())
                    .numeroCadastro(request.numeroCadastro())
                    .cpf(request.cpf())
                    .email(request.email())
                    .senhaHash(senhaHash)
                    .dataNascimento(request.dataNascimento())
                    .build();

            case ADMIN -> Administrador.builder()
                    .nome(request.nome())
                    .numeroCadastro(request.numeroCadastro())
                    .cpf(request.cpf())
                    .email(request.email())
                    .senhaHash(senhaHash)
                    .dataNascimento(request.dataNascimento())
                    .build();
        };
    }

    default Perfil perfilDe(Usuario usuario) {

        if (usuario instanceof Aluno) return Perfil.ALUNO;

        if (usuario instanceof Administrador) return Perfil.ADMIN;

        return Perfil.ATENDENTE;
    }

    default String matriculaDe(Usuario usuario) {

        return usuario instanceof Aluno aluno ? aluno.getMatricula() : null;
    }

    default Long turmaIdDe(Usuario usuario) {

        return usuario instanceof Aluno aluno && aluno.getTurma() != null ? aluno.getTurma().getId() : null;
    }
}