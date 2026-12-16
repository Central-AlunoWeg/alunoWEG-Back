package br.senai.alunoweg.dto;

import br.senai.alunoweg.enums.Perfil;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record UsuarioRequest(

        @NotNull(message = "é obrigatório")
        Perfil perfil,

        @NotBlank @Size(max = 120)
        String nome,

        @NotBlank @Size(max = 20)
        String numeroCadastro,

        @NotBlank
        @Pattern(regexp = "\\d{11}", message = "deve ter 11 dígitos, somente números")
        String cpf,

        @NotBlank @Email @Size(max = 160)
        String email,
        
        @NotBlank @Size(min = 8, max = 72)
        String senha,

        @Past
        LocalDate dataNascimento,

        // Só para ALUNO
        @Size(max = 20)
        String matricula,

        // Só para ALUNO
        Long turmaId
) {

    @AssertTrue(message = "matricula e turmaId são obrigatórios para ALUNO")
    public boolean isDadosDeAlunoValidos() {
        if (perfil != Perfil.ALUNO) return true;
        return matricula != null && !matricula.isBlank() && turmaId != null;
    }
}
