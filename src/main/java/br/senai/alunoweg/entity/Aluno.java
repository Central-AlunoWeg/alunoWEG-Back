package br.senai.alunoweg.entity;


import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;


@Entity
@DiscriminatorValue("ALUNO")
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class Aluno extends Usuario {


    // Colunas "matricula" e "turma_id" da tabela usuarios, preenchidas só para ALUNO.
    // O CHECK ck_usuarios_aluno da V1 exige as duas quando o perfil é ALUNO.
    @Column(unique = true, length = 20)
    private String matricula;


    // Turma 1 tem 0..* alunos.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "turma_id")
    private Turma turma;
}