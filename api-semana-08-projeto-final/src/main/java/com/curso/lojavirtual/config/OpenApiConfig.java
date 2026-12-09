package com.curso.lojavirtual.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Loja Virtual API",
        version = "1.0.0",
        description = "API REST da Loja Virtual: usuários, produtos e pedidos. "
                + "Para rotas protegidas: faça POST /login, copie o token e clique em Authorize."))
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Cole apenas o token retornado pelo POST /login (sem a palavra Bearer).")
public class OpenApiConfig {
}
