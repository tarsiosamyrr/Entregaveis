package com.curso.lojavirtual.controller;

import com.curso.lojavirtual.dto.UsuarioResponse;
import com.curso.lojavirtual.exception.ApiError;
import com.curso.lojavirtual.security.UsuarioAutenticado;
import com.curso.lojavirtual.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Perfil", description = "Dados do usuário logado")
@SecurityRequirement(name = "bearerAuth")
public class PerfilController {

    private final UsuarioService usuarioService;

    public PerfilController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/perfil")
    @Operation(summary = "Retorna o usuário dono do token (rota privada)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Perfil do usuário logado"),
            @ApiResponse(responseCode = "401", description = "Sem token, token inválido ou expirado",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<UsuarioResponse> perfil(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.ok(usuarioService.buscarPorId(usuario.id()));
    }
}
