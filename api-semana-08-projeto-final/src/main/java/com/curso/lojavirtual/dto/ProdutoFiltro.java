package com.curso.lojavirtual.dto;

import java.math.BigDecimal;

public record ProdutoFiltro(String categoria, Boolean ativo, BigDecimal minPrice,
                            BigDecimal maxPrice, String search) {
}
