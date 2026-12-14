package br.senai.alunoweg.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
@Entity
@Table(name = "faq")
public class FAQ {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idFAQ;

    @Column(name = "pergunta", length = 150, nullable = false)
    private String pergunta;

    @Column(name = "resposta", length = 150, nullable = false)
    private String resposta;

    @Column(name = "categoria", nullable = false)
    private CategoriaFAQ categoria;

    @Column(name = "data_atualizacao", nullable = false)
    private LocalDate dataAtualizacao;
}
