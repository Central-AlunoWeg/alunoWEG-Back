package br.senai.alunoweg.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.web.service.annotation.GetExchange;

import java.util.List;

@NoArgsConstructor
@Getter
@Setter
@SuperBuilder
@Entity
@Table(name = "atendente")
public class Atendente extends Usuario{

    @OneToMany(mappedBy = "atendente")
    private List<Solicitacao> solicitacoes;
}
