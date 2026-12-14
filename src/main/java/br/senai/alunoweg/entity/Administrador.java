package br.senai.alunoweg.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@NoArgsConstructor
@Getter
@Setter
@SuperBuilder
@Entity
@Table(name = "administrador")
@PrimaryKeyJoinColumn(
        name = "id_usuario",
        referencedColumnName = "id_usuario"
)
public class Administrador extends Usuario {

}