package br.senai.alunoweg.model;

import br.senai.alunoweg.enums.ExigenciaDeclaracao;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tipos_solicitacao")
@Getter
@Setter
@NoArgsConstructor
public class TipoSolicitacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(name = "exige_declaracao", nullable = false, length = 10)
    private ExigenciaDeclaracao exigeDeclaracao = ExigenciaDeclaracao.NAO;

    @Column(name = "exige_horario", nullable = false)
    private Boolean exigeHorario = false;

    @Column(name = "motivo_obrigatorio", nullable = false)
    private Boolean motivoObrigatorio = false;

    @Column(nullable = false)
    private Boolean ativo = true;
}