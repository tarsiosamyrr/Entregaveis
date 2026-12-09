package com.curso.lojavirtual.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record PedidoRequest(

        @NotNull(message = "O usuário é obrigatório.")
        Long usuarioId,

        @NotEmpty(message = "O pedido deve ter pelo menos 1 item.")
        List<@Valid @NotNull(message = "O item não pode ser nulo.") ItemPedidoRequest> itens
) {
}
