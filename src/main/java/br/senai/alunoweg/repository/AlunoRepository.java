package br.senai.alunoweg.repository;

import br.senai.alunoweg.entity.Aluno;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlunoRepository extends JpaRepository<Aluno, Long> {

    boolean existsByMatricula(String matricula);


    boolean existsByMatriculaAndIdNot(String matricula, Long id);

}
