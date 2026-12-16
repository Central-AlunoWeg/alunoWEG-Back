package br.senai.alunoweg.repository;

import br.senai.alunoweg.entity.Aluno;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AlunoRepository extends JpaRepository<Aluno, Long> {

    Optional<Aluno> findByIdAndAtivoTrue(Long id);
}
