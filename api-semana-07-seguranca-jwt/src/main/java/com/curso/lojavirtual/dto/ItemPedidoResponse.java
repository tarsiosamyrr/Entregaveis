package com.curso.lojavirtual.dto;

import java.math.BigDecimal;

public record ItemPedidoResponse(Long produtoId, String produto, Integer quantidade,
                                 BigDecimal precoUnitario, BigDecimal subtotal) {
}
