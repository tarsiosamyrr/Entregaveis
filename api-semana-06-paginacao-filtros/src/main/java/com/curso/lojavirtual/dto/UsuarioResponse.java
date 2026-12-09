package com.curso.lojavirtual.dto;

import java.time.LocalDateTime;

public record UsuarioResponse(Long id, String nome, String email, Integer idade, LocalDateTime criadoEm) {
}
