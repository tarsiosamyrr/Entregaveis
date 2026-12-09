package com.curso.lojavirtual.exception;

import org.springframework.http.HttpStatus;

import java.util.List;

public class RequisicaoInvalidaException extends ApiException {

    public RequisicaoInvalidaException(String message, List<FieldErrorDetail> details) {
        super(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", message, details);
    }
}
