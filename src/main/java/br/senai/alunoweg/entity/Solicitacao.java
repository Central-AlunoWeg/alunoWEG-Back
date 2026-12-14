package br.senai.alunoweg.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
@Entity
@Table(name = "Solicitacao")
public class Solicitacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idSolicitacao;

    @Column(name = "protocolo", nullable = false)
    private String protocolo;

    @Column(length = 300)
    private String descricao;

    @Column(name = "data_ocorrido", nullable = false)
    private LocalDate dataOcorrido;

    @Column(name = "horario", nullable = false)
    private LocalTime horario;

    @Column(name = "status_solicitacao", nullable = false)
    private StatusSolicitacao status;

    @Column(name = "justificativa", length = 300, nullable = false)
    private String justificativa;

    @ManyToOne
    @JoinColumn(name = "id_aluno", nullable = false)
    private Aluno aluno;

    @ManyToOne
    @JoinColumn(name = "id_tipo", nullable = false)
    private TipoSolicitacao tipoSolicitacao;

    @ManyToOne
    @JoinColumn(name = "id_atendente")
    private Atendente atendente;

    @OneToMany(mappedBy = "solicitacao")
    private List<Anexo> anexos;

    @OneToMany(mappedBy = "solicitacao")
    private List<HistoricoStatus> historicos;
}
