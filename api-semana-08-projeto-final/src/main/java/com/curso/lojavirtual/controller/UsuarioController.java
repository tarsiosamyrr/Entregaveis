package com.curso.lojavirtual.controller;

import com.curso.lojavirtual.dto.PageResponse;
import com.curso.lojavirtual.dto.UsuarioResponse;
import com.curso.lojavirtual.exception.ApiError;
import com.curso.lojavirtual.security.UsuarioAutenticado;
import com.curso.lojavirtual.service.ProdutoService;
import com.curso.lojavirtual.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/usuarios")
@Tag(name = "Usuários (admin)", description = "Gestão de usuários — somente perfil ADMIN")
@SecurityRequirement(name = "bearerAuth")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    @Operation(summary = "Lista usuários com paginação (admin)")
    public ResponseEntity<PageResponse<UsuarioResponse>> listar(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit,
            HttpServletRequest request) {
        int limiteEfetivo = limit < 1 ? limit : ProdutoService.limiteEfetivo(limit);
        Page<UsuarioResponse> pagina = usuarioService.listar(page, limiteEfetivo);
        return ResponseEntity.ok(PaginacaoLinks.montar(pagina, page, limiteEfetivo, request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um usuário pelo id (admin)")
    public ResponseEntity<UsuarioResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.buscarPorId(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui um usuário (admin)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Usuário excluído"),
            @ApiResponse(responseCode = "401", description = "Sem token ou token inválido",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "403", description = "Usuário logado não é ADMIN",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Usuário possui pedidos",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<Void> remover(@PathVariable Long id,
                                        @AuthenticationPrincipal UsuarioAutenticado admin) {
        usuarioService.remover(id, admin.id());
        return ResponseEntity.noContent().build();
    }
}
