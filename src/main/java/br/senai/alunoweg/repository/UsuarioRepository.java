package br.senai.alunoweg.repository;

import br.senai.alunoweg.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByIdAndAtivoTrue(Long id);
}
