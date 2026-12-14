package br.senai.alunoweg.entity;

import br.senai.alunoweg.enums.StatusSolicitacao;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

// Histórico imutável (RNF010): só inserir, nunca atualizar ou apagar.
@Entity
@Table(name = "historico_status")
@Getter
@Setter
@NoArgsConstructor
public class HistoricoStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "solicitacao_id", nullable = false, updatable = false)
    private Solicitacao solicitacao;

    // Nulo no primeiro registro (criação da solicitação).
    @Enumerated(EnumType.STRING)
    @Column(name = "status_anterior", length = 30, updatable = false)
    private StatusSolicitacao statusAnterior;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_novo", nullable = false, length = 30, updatable = false)
    private StatusSolicitacao statusNovo;

    @Column(columnDefinition = "TEXT", updatable = false)
    private String justificativa;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "alterado_por", nullable = false, updatable = false)
    private Usuario alteradoPor;

    @CreationTimestamp
    @Column(name = "data_alteracao", nullable = false, updatable = false)
    private LocalDateTime dataAlteracao;
}