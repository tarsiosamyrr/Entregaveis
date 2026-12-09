package com.curso.lojavirtual.dto;

import java.math.BigDecimal;

public record ProdutoResponse(Long id, String nome, String descricao, BigDecimal preco,
                              Integer estoque, Boolean ativo, String categoria, String categoriaSlug) {
}
