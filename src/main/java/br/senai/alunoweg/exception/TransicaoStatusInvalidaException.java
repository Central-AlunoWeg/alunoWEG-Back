package br.senai.alunoweg.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

// Tratada pelo GlobalExceptionHandler como qualquer ResponseStatusException: vira 409 + mensagem.
public class TransicaoStatusInvalidaException extends ResponseStatusException {

    public TransicaoStatusInvalidaException(String mensagem) {
        super(HttpStatus.CONFLICT, mensagem);
    }
}
