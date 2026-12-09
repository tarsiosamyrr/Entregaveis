package com.curso.lojavirtual.security;

import com.curso.lojavirtual.model.Perfil;

public record UsuarioAutenticado(Long id, String email, Perfil perfil) {

    public boolean isAdmin() {
        return perfil == Perfil.ADMIN;
    }
}
