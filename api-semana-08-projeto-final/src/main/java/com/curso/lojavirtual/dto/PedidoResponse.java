package com.curso.lojavirtual.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(Long id, Long usuarioId, LocalDateTime dataPedido, String status,
                             List<ItemPedidoResponse> itens, BigDecimal total) {
}
