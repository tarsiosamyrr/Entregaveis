package com.curso.lojavirtual.exception;

import org.springframework.http.HttpStatus;

import java.util.List;

public class EstoqueInsuficienteException extends ApiException {

    public EstoqueInsuficienteException(String campo, String produto, int disponivel, int solicitado) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, "INSUFFICIENT_STOCK",
                "Estoque insuficiente para concluir o pedido.",
                List.of(new FieldErrorDetail(campo,
                        "Produto '" + produto + "': solicitado " + solicitado + ", disponível " + disponivel + ".")));
    }
}
