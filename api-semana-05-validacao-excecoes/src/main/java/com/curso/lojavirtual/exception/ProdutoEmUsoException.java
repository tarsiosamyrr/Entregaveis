package com.curso.lojavirtual.exception;

import org.springframework.http.HttpStatus;

public class ProdutoEmUsoException extends ApiException {

    public ProdutoEmUsoException(Long id) {
        super(HttpStatus.CONFLICT, "PRODUCT_IN_USE",
                "O produto " + id + " já possui pedidos e não pode ser excluído. Desative-o (ativo = false).");
    }
}
