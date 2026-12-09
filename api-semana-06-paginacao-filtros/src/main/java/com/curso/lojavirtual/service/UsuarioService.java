package com.curso.lojavirtual.service;

import com.curso.lojavirtual.dto.UsuarioRequest;
import com.curso.lojavirtual.dto.UsuarioResponse;
import com.curso.lojavirtual.exception.RecursoNaoEncontradoException;
import com.curso.lojavirtual.exception.UsuarioJaExisteException;
import com.curso.lojavirtual.model.Usuario;
import com.curso.lojavirtual.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public UsuarioResponse criar(UsuarioRequest request) {
        String email = request.email().trim().toLowerCase();

        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new UsuarioJaExisteException(email);
        }

        Usuario usuario = new Usuario();
        usuario.setNome(request.nome().trim());
        usuario.setEmail(email);
        usuario.setIdade(request.idade());

        return toResponse(usuarioRepository.save(usuario));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorId(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário", id));
        return toResponse(usuario);
    }

    private UsuarioResponse toResponse(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNome(), u.getEmail(), u.getIdade(), u.getCriadoEm());
    }
}
