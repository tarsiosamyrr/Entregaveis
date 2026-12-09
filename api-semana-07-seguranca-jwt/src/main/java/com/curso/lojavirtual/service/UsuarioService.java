package com.curso.lojavirtual.service;

import com.curso.lojavirtual.dto.UsuarioResponse;
import com.curso.lojavirtual.exception.ParametroInvalidoException;
import com.curso.lojavirtual.exception.RecursoNaoEncontradoException;
import com.curso.lojavirtual.exception.RequisicaoInvalidaException;
import com.curso.lojavirtual.exception.UsuarioComPedidosException;
import com.curso.lojavirtual.model.Usuario;
import com.curso.lojavirtual.repository.PedidoRepository;
import com.curso.lojavirtual.repository.UsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PedidoRepository pedidoRepository;

    public UsuarioService(UsuarioRepository usuarioRepository, PedidoRepository pedidoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.pedidoRepository = pedidoRepository;
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorId(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário", id));
        return toResponse(usuario);
    }

    @Transactional(readOnly = true)
    public Page<UsuarioResponse> listar(int page, int limit) {
        if (page < 1) {
            throw new ParametroInvalidoException("page", "A página deve ser maior ou igual a 1.");
        }
        if (limit < 1) {
            throw new ParametroInvalidoException("limit", "O limite deve ser maior ou igual a 1.");
        }
        return usuarioRepository.findAll(PageRequest.of(page - 1, limit, Sort.by("id")))
                .map(UsuarioService::toResponse);
    }

    @Transactional
    public void remover(Long id, Long idDoAdminLogado) {
        if (id.equals(idDoAdminLogado)) {
            throw new RequisicaoInvalidaException("Um administrador não pode excluir a própria conta.", List.of());
        }
        if (!usuarioRepository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Usuário", id);
        }
        if (pedidoRepository.existsByUsuarioId(id)) {
            throw new UsuarioComPedidosException(id);
        }
        usuarioRepository.deleteById(id);
    }

    /** Conversão Entity -> DTO. A senha (hash) nunca sai da API. */
    static UsuarioResponse toResponse(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNome(), u.getEmail(), u.getIdade(),
                u.getPerfil().name(), u.getCriadoEm());
    }
}
