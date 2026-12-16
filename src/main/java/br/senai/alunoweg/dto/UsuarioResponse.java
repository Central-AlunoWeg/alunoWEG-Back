package br.senai.alunoweg.dto;

import br.senai.alunoweg.entity.Aluno;
import br.senai.alunoweg.entity.Usuario;
import br.senai.alunoweg.enums.Perfil;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record UsuarioResponse(
        Long id,
        String nome,
        String numeroCadastro,
        String cpf,
        String email,
        LocalDate dataNascimento,
        Perfil perfil,
        Boolean ativo,
        LocalDateTime criadoEm,
        String matricula,   // null se não for aluno
        Long turmaId        // null se não for aluno
) {

    public static UsuarioResponse from(Usuario usuario) {
        String matricula = null;
        Long turmaId = null;

        if (usuario instanceof Aluno aluno) {
            matricula = aluno.getMatricula();
            turmaId = aluno.getTurma() != null ? aluno.getTurma().getId() : null;
        }

        return new UsuarioResponse(
                usuario.getId(), usuario.getNome(), usuario.getNumeroCadastro(), usuario.getCpf(),
                usuario.getEmail(), usuario.getDataNascimento(), usuario.getPerfil(),
                usuario.getAtivo(), usuario.getCriadoEm(), matricula, turmaId);
    }
}
