package br.senai.alunoweg.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
@Entity
@Table(name = "turma")
public class Turma {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idTurma;

    @Column(name = "nome", length = 50, nullable = false)
    private String nome;

    @Column(name = "quantidade_alunos", nullable = false)
    private Integer quantidadeAlunos;

    @OneToMany(mappedBy = "turma")
    private List<Aluno> alunos;

}
