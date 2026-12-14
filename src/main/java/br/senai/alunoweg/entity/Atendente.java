package br.senai.alunoweg.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@DiscriminatorValue("ATENDENTE")
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class Atendente extends Usuario {
}