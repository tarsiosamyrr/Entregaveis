package com.curso.lojavirtual.exception;

import org.springframework.http.HttpStatus;

import java.util.List;

public class UsuarioJaExisteException extends ApiException {

    public UsuarioJaExisteException(String email) {
        super(HttpStatus.CONFLICT, "USER_ALREADY_EXISTS",
                "Já existe um usuário cadastrado com este e-mail.",
                List.of(new FieldErrorDetail("email", "O e-mail " + email + " já está em uso.")));
    }
}
