package com.curso.lojavirtual.service;

import com.curso.lojavirtual.dto.LoginRequest;
import com.curso.lojavirtual.dto.LoginResponse;
import com.curso.lojavirtual.dto.RegisterRequest;
import com.curso.lojavirtual.dto.UsuarioResponse;
import com.curso.lojavirtual.exception.CredenciaisInvalidasException;
import com.curso.lojavirtual.exception.UsuarioJaExisteException;
import com.curso.lojavirtual.model.Perfil;
import com.curso.lojavirtual.model.Usuario;
import com.curso.lojavirtual.repository.UsuarioRepository;
import com.curso.lojavirtual.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public UsuarioResponse registrar(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new UsuarioJaExisteException(email);
        }

        Usuario usuario = new Usuario();
        usuario.setNome(request.nome().trim());
        usuario.setEmail(email);
        usuario.setIdade(request.idade());
        usuario.setSenha(passwordEncoder.encode(request.senha()));  
        usuario.setPerfil(Perfil.COMUM);                              

        return UsuarioService.toResponse(usuarioRepository.save(usuario));
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        Optional<Usuario> encontrado = usuarioRepository.findByEmailIgnoreCase(request.email().trim());

        if (encontrado.isEmpty() || !passwordEncoder.matches(request.senha(), encontrado.get().getSenha())) {
            throw new CredenciaisInvalidasException();
        }

        Usuario usuario = encontrado.get();
        String token = jwtService.gerarToken(usuario);
        return new LoginResponse(token, "Bearer", jwtService.getExpiracaoSegundos(), UsuarioService.toResponse(usuario));
    }
}
