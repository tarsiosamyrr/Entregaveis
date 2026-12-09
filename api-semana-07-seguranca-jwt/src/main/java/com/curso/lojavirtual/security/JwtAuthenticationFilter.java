package com.curso.lojavirtual.security;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    public static final String ATRIBUTO_ERRO_JWT = "jwt.erro";

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7).trim();
            try {
                UsuarioAutenticado usuario = jwtService.validarToken(token);
                var autoridade = new SimpleGrantedAuthority("ROLE_" + usuario.perfil().name());
                var autenticacao = new UsernamePasswordAuthenticationToken(usuario, null, List.of(autoridade));
                SecurityContextHolder.getContext().setAuthentication(autenticacao);
            } catch (ExpiredJwtException e) {
                request.setAttribute(ATRIBUTO_ERRO_JWT, "TOKEN_EXPIRED");
            } catch (JwtException | IllegalArgumentException e) {
                request.setAttribute(ATRIBUTO_ERRO_JWT, "TOKEN_INVALID");
            }
        }

        chain.doFilter(request, response);
    }
}
