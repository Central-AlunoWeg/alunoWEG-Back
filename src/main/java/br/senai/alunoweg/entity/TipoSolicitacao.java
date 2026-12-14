package br.senai.alunoweg.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalTime;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
@Entity
@Table(name = "tipo_solicitacao")
public class TipoSolicitacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idTipo;

    @Column(name = "nome", nullable = false, length = 100)
    private String nome;

    @Column(name = "exige_declaracao", nullable = false)
    private ExigenciaDeclaracao declaracao;

    @Column(name = "exige_horario", nullable = false)
    private LocalTime horario;

    @Column(name = "motivo_obrigatorio", nullable = false)
    private Boolean motivoObrigatorio;

    @Column(name = "ativo", nullable = false)
    private Boolean ativo;

    @OneToMany(mappedBy = "tipoSolicitacao")
    private List<Solicitacao> solicitacoes;


}
