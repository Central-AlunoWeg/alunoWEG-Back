package br.senai.alunoweg.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@SuperBuilder
@Entity
@Table(name = "usuario")
@Inheritance(strategy = InheritanceType.JOINED)
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Long id;

    @Column(name = "nome", nullable = false, length = 120)
    private String nome;

    @Column(name = "numero_cadastro", nullable = false, length = 20)
    private Integer numeroCadastro;

    @Column(name = "cpf", nullable = false,length = 11)
    private Integer cpf;

    @Column(name = "email", nullable = false, length = 160)
    private String email;

    @Column(name = "senha_hash", length = 100, nullable = false)
    private String senha;

    @Column(name = "ativo", nullable = false)
    private Boolean ativo;

    @Column(name = "perfil")

    @Column(name = "criado_em", nullable = false);
    private LocalDate criadoEm;

    @Column(name = "data_nascimento", nullable = false)
    private LocalDate dataNascimento;

    @OneToMany(mappedBy = "usuario")
    private List<Notificacao> notificacoes;
}