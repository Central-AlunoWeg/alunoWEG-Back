package br.senai.alunoweg.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record UsuarioAtualizacaoRequest(

        @NotBlank(message = "Nome é obrigatório")
        @Size(max = 120)
        String nome,

        @NotBlank(message = "Número de cadastro é obrigatório")
        @Size(max = 20)
        String numeroCadastro,

        @NotBlank(message = "CPF é obrigatório")
        @Pattern(regexp = "\\d{11}", message = "CPF deve conter 11 dígitos")
        String cpf,

        @NotBlank(message = "E-mail é obrigatório")
        @Email
        @Size(max = 160)
        String email,

        @Size(min = 8, max = 72)
        String senha,

        @Past
        LocalDate dataNascimento,

        // Utilizados somente quando o usuário for ALUNO.
        @Size(max = 20)
        String matricula,

        Long turmaId
) {
}
