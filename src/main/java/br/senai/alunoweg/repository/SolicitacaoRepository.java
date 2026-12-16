package br.senai.alunoweg.repository;

import br.senai.alunoweg.entity.Solicitacao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SolicitacaoRepository extends JpaRepository<Solicitacao, Long> {

    Page<Solicitacao> findAllByAluno_IdOrderByCriadoEmDesc(Long alunoId, Pageable pageable);
}
