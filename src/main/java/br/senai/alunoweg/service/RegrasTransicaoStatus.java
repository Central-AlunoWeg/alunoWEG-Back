package br.senai.alunoweg.service;

import br.senai.alunoweg.enums.StatusSolicitacao;
import br.senai.alunoweg.exception.TransicaoStatusInvalidaException;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import static br.senai.alunoweg.enums.StatusSolicitacao.*;

/**
 * Único ponto do backend com a tabela de transições de status (RF005B).
 * Qualquer mudança de status deve passar por {@link #validar}.
 *
 * <pre>
 * ENVIADA                 -> EM_ANALISE, CANCELADA
 * EM_ANALISE              -> PENDENTE_COMPLEMENTACAO, APROVADA, RECUSADA
 * PENDENTE_COMPLEMENTACAO -> EM_ANALISE, CANCELADA
 * APROVADA                -> (final, sem saída)
 * RECUSADA                -> (final, sem saída)
 * CANCELADA               -> (final, sem saída)
 * </pre>
 */
public final class RegrasTransicaoStatus {

    private static final Map<StatusSolicitacao, Set<StatusSolicitacao>> TRANSICOES = criarTabela();

    private RegrasTransicaoStatus() {
    }

    private static Map<StatusSolicitacao, Set<StatusSolicitacao>> criarTabela() {
        Map<StatusSolicitacao, Set<StatusSolicitacao>> tabela = new EnumMap<>(StatusSolicitacao.class);
        tabela.put(ENVIADA, EnumSet.of(EM_ANALISE, CANCELADA));
        tabela.put(EM_ANALISE, EnumSet.of(PENDENTE_COMPLEMENTACAO, APROVADA, RECUSADA));
        tabela.put(PENDENTE_COMPLEMENTACAO, EnumSet.of(EM_ANALISE, CANCELADA));
        tabela.put(APROVADA, EnumSet.noneOf(StatusSolicitacao.class));
        tabela.put(RECUSADA, EnumSet.noneOf(StatusSolicitacao.class));
        tabela.put(CANCELADA, EnumSet.noneOf(StatusSolicitacao.class));
        return Collections.unmodifiableMap(tabela);
    }

    public static Set<StatusSolicitacao> destinosPermitidos(StatusSolicitacao atual) {
        return Collections.unmodifiableSet(TRANSICOES.getOrDefault(atual, EnumSet.noneOf(StatusSolicitacao.class)));
    }

    public static boolean podeTransitar(StatusSolicitacao atual, StatusSolicitacao novo) {
        return atual != null && novo != null && destinosPermitidos(atual).contains(novo);
    }

    public static boolean isFinal(StatusSolicitacao status) {
        return destinosPermitidos(status).isEmpty();
    }

    /** Lança 409 (CONFLICT) com mensagem clara quando a transição não é permitida. */
    public static void validar(StatusSolicitacao atual, StatusSolicitacao novo) {
        if (podeTransitar(atual, novo)) {
            return;
        }

        String mensagem;
        if (isFinal(atual)) {
            mensagem = "Transição de status inválida: a solicitação está " + atual
                    + ", que é um status final e não pode mais ser alterado.";
        } else if (atual == novo) {
            mensagem = "Transição de status inválida: a solicitação já está " + atual + ".";
        } else {
            mensagem = "Transição de status inválida: não é possível mudar de " + atual + " para " + novo
                    + ". Destinos permitidos a partir de " + atual + ": " + destinosPermitidos(atual) + ".";
        }
        throw new TransicaoStatusInvalidaException(mensagem);
    }
}
