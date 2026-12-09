package com.curso.lojavirtual.exception;

import org.springframework.http.HttpStatus;

import java.util.List;

public class ParametroInvalidoException extends ApiException {

    public ParametroInvalidoException(String parametro, String mensagem) {
        super(HttpStatus.BAD_REQUEST, "INVALID_PARAMETER", "Parâmetro de consulta inválido.",
                List.of(new FieldErrorDetail(parametro, mensagem)));
    }
}
