package br.senai.alunoweg.entity;


import jakarta.persistence.*;
import lombok.*;


import java.util.ArrayList;
import java.util.List;


@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
@Entity
@Table(name = "turmas")
public class Turma {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(name = "nome", length = 100, nullable = false, unique = true)
    private String nome;


    @Builder.Default
    @Column(name = "quantidade_alunos", nullable = false)
    private Integer quantidadeAlunos = 0;


    // Caso de uso "Cadastrar Turma" estende "Inativar".
    @Builder.Default
    @Column(nullable = false)
    private Boolean ativo = true;


    // Administrador 1 gerencia 0..* turmas.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "administrador_id", nullable = false)
    private Administrador administrador;


    // Turma 1 tem 0..* alunos; a FK fica em usuarios.turma_id.
    @Builder.Default
    @OneToMany(mappedBy = "turma")
    private List<Aluno> alunos = new ArrayList<>();
}