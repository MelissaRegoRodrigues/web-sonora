package com.sonora.service;

import com.sonora.exception.ConflitoException;
import com.sonora.exception.CredenciaisInvalidasException;
import com.sonora.model.Usuario;
import com.sonora.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public Usuario cadastrar(Usuario usuario) {
        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new ConflitoException("Email ja cadastrado");
        }
        return usuarioRepository.save(usuario);
    }

    public Usuario autenticar(String email, String senha) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new CredenciaisInvalidasException("Email ou senha invalidos"));
        if (!usuario.getSenha().equals(senha)) {
            throw new CredenciaisInvalidasException("Email ou senha invalidos");
        }
        return usuario;
    }
}
