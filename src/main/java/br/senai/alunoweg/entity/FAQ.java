package br.senai.alunoweg.entity;


import br.senai.alunoweg.enums.CategoriaFAQ;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UpdateTimestamp;


import java.time.LocalDate;


@Entity
@Table(name = "faq")
@Getter
@Setter
@NoArgsConstructor
public class FAQ {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(nullable = false)
    private String pergunta;


    @Column(nullable = false, columnDefinition = "TEXT")
    private String resposta;


    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CategoriaFAQ categoria;


    // RF006: só perguntas ativas aparecem.
    @Column(nullable = false)
    private Boolean ativo = true;


    @UpdateTimestamp
    @Column(name = "data_atualizacao", nullable = false)
    private LocalDate dataAtualizacao;


    // Administrador 1 gerencia 0..* FAQs.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "administrador_id", nullable = false)
    private Administrador administrador;
}