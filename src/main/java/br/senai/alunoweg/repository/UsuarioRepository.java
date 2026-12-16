package br.senai.alunoweg.repository;

import br.senai.alunoweg.entity.Usuario;
import br.senai.alunoweg.enums.Perfil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    boolean existsByEmail(String email);

    boolean existsByCpf(String cpf);

    boolean existsByNumeroCadastro(String numeroCadastro);

    Optional<Usuario> findByEmail(String email);

    @Query("""
            SELECT u FROM Usuario u
            WHERE (:busca IS NULL
                   OR LOWER(u.nome) LIKE LOWER(CONCAT('%', :busca, '%'))
                   OR u.numeroCadastro LIKE CONCAT('%', :busca, '%'))
              AND (:perfil IS NULL OR u.perfil = :perfil)
            """)
    Page<Usuario> buscar(@Param("busca") String busca,
                         @Param("perfil") Perfil perfil,
                         Pageable pageable);


    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByCpfAndIdNot(String cpf, Long id);

    boolean existsByNumeroCadastroAndIdNot(String numeroCadastro, Long id);

}