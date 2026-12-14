package br.senai.alunoweg.entity;

import br.senai.alunoweg.enums.FormatoAnexo;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "anexos")
@Getter
@Setter
@NoArgsConstructor
public class Anexo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "solicitacao_id", nullable = false)
    private Solicitacao solicitacao;

    @Column(name = "nome_arquivo", nullable = false)
    private String nomeArquivo;

    // Nome do arquivo em disco (UUID); o caminho nunca é exposto ao cliente (RNF009).
    @Column(name = "nome_armazenado", nullable = false, unique = true, length = 36)
    private String nomeArmazenado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 4)
    private FormatoAnexo formato;

    @Column(name = "tamanho_bytes", nullable = false)
    private Long tamanhoBytes;

    @CreationTimestamp
    @Column(name = "data_envio", nullable = false, updatable = false)
    private LocalDateTime dataEnvio;
}