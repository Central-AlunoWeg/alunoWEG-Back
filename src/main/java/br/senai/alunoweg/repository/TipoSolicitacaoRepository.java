package br.senai.alunoweg.repository;

import br.senai.alunoweg.entity.TipoSolicitacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TipoSolicitacaoRepository extends JpaRepository<TipoSolicitacao, Long> {

    List<TipoSolicitacao> findAllByAtivoTrueOrderByNomeAsc();

    Optional<TipoSolicitacao> findByIdAndAtivoTrue(Long id);
}
