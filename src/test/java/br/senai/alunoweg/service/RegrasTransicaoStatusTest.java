package br.senai.alunoweg.service;

import br.senai.alunoweg.enums.StatusSolicitacao;
import br.senai.alunoweg.exception.TransicaoStatusInvalidaException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.HttpStatus;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Stream;

import static br.senai.alunoweg.enums.StatusSolicitacao.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Cobre a matriz completa (6 x 6 = 36 pares): cada par é testado
 * como válido ou como inválido, conforme a tabela esperada abaixo.
 */
class RegrasTransicaoStatusTest {

    // Tabela esperada, escrita de forma independente da implementação.
    private static final Set<String> VALIDAS = Set.of(
            "ENVIADA->EM_ANALISE",
            "ENVIADA->CANCELADA",
            "EM_ANALISE->PENDENTE_COMPLEMENTACAO",
            "EM_ANALISE->APROVADA",
            "EM_ANALISE->RECUSADA",
            "PENDENTE_COMPLEMENTACAO->EM_ANALISE",
            "PENDENTE_COMPLEMENTACAO->CANCELADA"
    );

    private static Stream<Arguments> todosOsPares() {
        return Arrays.stream(StatusSolicitacao.values())
                .flatMap(de -> Arrays.stream(StatusSolicitacao.values()).map(para -> Arguments.of(de, para)));
    }

    private static Stream<Arguments> transicoesValidas() {
        return todosOsPares().filter(a -> VALIDAS.contains(a.get()[0] + "->" + a.get()[1]));
    }

    private static Stream<Arguments> transicoesInvalidas() {
        return todosOsPares().filter(a -> !VALIDAS.contains(a.get()[0] + "->" + a.get()[1]));
    }

    @ParameterizedTest(name = "{0} -> {1} é permitida")
    @MethodSource("transicoesValidas")
    void transicaoValidaNaoLancaErro(StatusSolicitacao de, StatusSolicitacao para) {
        assertThat(RegrasTransicaoStatus.podeTransitar(de, para)).isTrue();
        assertThatCode(() -> RegrasTransicaoStatus.validar(de, para)).doesNotThrowAnyException();
    }

    @ParameterizedTest(name = "{0} -> {1} é bloqueada com 409")
    @MethodSource("transicoesInvalidas")
    void transicaoInvalidaRetorna409ComMensagem(StatusSolicitacao de, StatusSolicitacao para) {
        assertThat(RegrasTransicaoStatus.podeTransitar(de, para)).isFalse();
        assertThatThrownBy(() -> RegrasTransicaoStatus.validar(de, para))
                .isInstanceOf(TransicaoStatusInvalidaException.class)
                .satisfies(ex -> {
                    TransicaoStatusInvalidaException erro = (TransicaoStatusInvalidaException) ex;
                    assertThat(erro.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(erro.getReason())
                            .startsWith("Transição de status inválida")
                            .contains(de.name());
                });
    }

    @Test
    void matrizTemSeteTransicoesValidasE29Invalidas() {
        assertThat(transicoesValidas().count()).isEqualTo(7);
        assertThat(transicoesInvalidas().count()).isEqualTo(29);
    }

    @ParameterizedTest(name = "{0} é status final, sem saída")
    @EnumSource(value = StatusSolicitacao.class, names = {"APROVADA", "RECUSADA", "CANCELADA"})
    void statusFinaisNaoTemSaida(StatusSolicitacao status) {
        assertThat(RegrasTransicaoStatus.isFinal(status)).isTrue();
        assertThat(RegrasTransicaoStatus.destinosPermitidos(status)).isEmpty();
        assertThatThrownBy(() -> RegrasTransicaoStatus.validar(status, EM_ANALISE))
                .hasMessageContaining("status final");
    }

    @ParameterizedTest(name = "{0} não é status final")
    @EnumSource(value = StatusSolicitacao.class, names = {"ENVIADA", "EM_ANALISE", "PENDENTE_COMPLEMENTACAO"})
    void statusNaoFinaisTemSaida(StatusSolicitacao status) {
        assertThat(RegrasTransicaoStatus.isFinal(status)).isFalse();
    }

    @Test
    void mensagemDeTransicaoNaoPermitidaListaDestinos() {
        assertThatThrownBy(() -> RegrasTransicaoStatus.validar(ENVIADA, APROVADA))
                .hasMessageContaining("não é possível mudar de ENVIADA para APROVADA")
                .hasMessageContaining("EM_ANALISE")
                .hasMessageContaining("CANCELADA");
    }

    @Test
    void mesmoStatusEhInvalido() {
        assertThatThrownBy(() -> RegrasTransicaoStatus.validar(EM_ANALISE, EM_ANALISE))
                .hasMessageContaining("já está EM_ANALISE");
    }

    @Test
    void destinosPermitidosNaoPodemSerAlterados() {
        Set<StatusSolicitacao> destinos = RegrasTransicaoStatus.destinosPermitidos(ENVIADA);
        assertThat(destinos).isEqualTo(EnumSet.of(EM_ANALISE, CANCELADA));
        assertThatThrownBy(() -> destinos.add(APROVADA)).isInstanceOf(UnsupportedOperationException.class);
    }
}
