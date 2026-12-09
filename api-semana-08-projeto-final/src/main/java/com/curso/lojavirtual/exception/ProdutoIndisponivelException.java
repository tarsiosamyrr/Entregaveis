package com.curso.lojavirtual.exception;

import org.springframework.http.HttpStatus;

import java.util.List;

public class ProdutoIndisponivelException extends ApiException {

    public ProdutoIndisponivelException(String campo, String produto) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, "PRODUCT_UNAVAILABLE",
                "Produto indisponível para venda.",
                List.of(new FieldErrorDetail(campo, "O produto '" + produto + "' está inativo.")));
    }
}
