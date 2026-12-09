package com.curso.lojavirtual.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ErrorResponseWriter writer;

    public RestAuthenticationEntryPoint(ErrorResponseWriter writer) {
        this.writer = writer;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        Object motivo = request.getAttribute(JwtAuthenticationFilter.ATRIBUTO_ERRO_JWT);
        response.setHeader("WWW-Authenticate", "Bearer");

        if ("TOKEN_EXPIRED".equals(motivo)) {
            writer.escrever(request, response, HttpStatus.UNAUTHORIZED, "TOKEN_EXPIRED",
                    "O token expirou. Faça login novamente.");
        } else if ("TOKEN_INVALID".equals(motivo)) {
            writer.escrever(request, response, HttpStatus.UNAUTHORIZED, "TOKEN_INVALID",
                    "Token inválido.");
        } else {
            writer.escrever(request, response, HttpStatus.UNAUTHORIZED, "UNAUTHORIZED",
                    "Autenticação necessária. Envie o header Authorization: Bearer <token>.");
        }
    }
}
