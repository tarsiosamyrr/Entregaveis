package com.curso.lojavirtual.exception;

import org.springframework.http.HttpStatus;

public class AcessoNegadoException extends ApiException {

    public AcessoNegadoException(String message) {
        super(HttpStatus.FORBIDDEN, "FORBIDDEN", message);
    }
}
