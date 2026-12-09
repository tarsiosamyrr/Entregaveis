package com.curso.lojavirtual.exception;

import org.springframework.http.HttpStatus;

public class RecursoNaoEncontradoException extends ApiException {

    public RecursoNaoEncontradoException(String recurso, Long id) {
        super(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", recurso + " com id " + id + " não foi encontrado(a).");
    }
}
