package com.curso.lojavirtual.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record PedidoRequest(

        @NotEmpty(message = "O pedido deve ter pelo menos 1 item.")
        List<@Valid @NotNull(message = "O item não pode ser nulo.") ItemPedidoRequest> itens
) {
}
