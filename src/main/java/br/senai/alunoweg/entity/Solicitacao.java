package br.senai.alunoweg.entity;


import br.senai.alunoweg.enums.StatusSolicitacao;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;


@Entity
@Table(name = "solicitacoes")
@Getter
@Setter
@NoArgsConstructor
public class Solicitacao {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    // Formato AAAA-NNNNNN (11 caracteres).
    @Column(nullable = false, unique = true, length = 11, updatable = false)
    private String protocolo;


    // Aluno 1 abre 0..* solicitações.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aluno_id", nullable = false, updatable = false)
    private Aluno aluno;


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tipo_solicitacao_id", nullable = false)
    private TipoSolicitacao tipoSolicitacao;


    @Column(columnDefinition = "TEXT")
    private String descricao;


    @Column(name = "data_ocorrido", nullable = false)
    private LocalDate dataOcorrido;


    private LocalTime horario;


    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusSolicitacao status;


    // Justificativa da última decisão do atendente.
    @Column(columnDefinition = "TEXT")
    private String justificativa;


    // Usuario, e não Atendente: o administrador também pode decidir (RF005).
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsavel_id")
    private Usuario responsavel;


    // Concorrência otimista (RNF012).
    @Version
    @Column(name = "versao", nullable = false)
    private Integer versao;


    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;


    @UpdateTimestamp
    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;
}