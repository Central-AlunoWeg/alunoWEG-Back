package br.senai.alunoweg.exception;

import java.util.List;

/** Padrão único de erro da API (RNF003): todo erro sai neste formato. */
public record ApiError(String codigo, String mensagem, List<CampoInvalido> campos) {

    public record CampoInvalido(String campo, String mensagem) {
    }

    public static ApiError of(String codigo, String mensagem) {
        return new ApiError(codigo, mensagem, List.of());
    }
}
