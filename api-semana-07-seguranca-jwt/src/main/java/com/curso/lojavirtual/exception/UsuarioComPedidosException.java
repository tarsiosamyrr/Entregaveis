package com.curso.lojavirtual.exception;

import org.springframework.http.HttpStatus;

public class UsuarioComPedidosException extends ApiException {

    public UsuarioComPedidosException(Long id) {
        super(HttpStatus.CONFLICT, "USER_HAS_ORDERS",
                "O usuário " + id + " possui pedidos e não pode ser excluído.");
    }
}
