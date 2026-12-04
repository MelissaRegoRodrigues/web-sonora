package com.sonora.service;

import com.sonora.exception.ConflitoException;
import com.sonora.exception.CredenciaisInvalidasException;
import com.sonora.model.Usuario;
import com.sonora.repository.UsuarioRepository;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private static final int ITERACOES = 120_000;
    private static final int TAMANHO_CHAVE = 256;
    private static final int TAMANHO_SALT = 16;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UsuarioRepository usuarioRepository;

    public Usuario cadastrar(Usuario usuario) {
        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new ConflitoException("Email ja cadastrado");
        }
        usuario.setSenha(gerarHash(usuario.getSenha()));
        return usuarioRepository.save(usuario);
    }

    public Usuario autenticar(String email, String senha) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new CredenciaisInvalidasException("Email ou senha invalidos"));
        String senhaSalva = usuario.getSenha();
        if (!senhaValida(senha, senhaSalva)) {
            throw new CredenciaisInvalidasException("Email ou senha invalidos");
        }
        // Mantém contas criadas antes da proteção e converte a senha ao entrar.
        if (!senhaSalva.startsWith("pbkdf2$")) {
            usuario.setSenha(gerarHash(senha));
            usuarioRepository.save(usuario);
        }
        return usuario;
    }

    private String gerarHash(String senha) {
        byte[] salt = new byte[TAMANHO_SALT];
        RANDOM.nextBytes(salt);
        byte[] hash = derivar(senha, salt, ITERACOES);
        return "pbkdf2$" + ITERACOES + "$" + Base64.getEncoder().encodeToString(salt)
                + "$" + Base64.getEncoder().encodeToString(hash);
    }

    private boolean senhaValida(String senha, String senhaSalva) {
        if (senha == null || senhaSalva == null) return false;
        if (!senhaSalva.startsWith("pbkdf2$")) {
            return MessageDigest.isEqual(
                    senha.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                    senhaSalva.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        }
        try {
            String[] partes = senhaSalva.split("\\$");
            if (partes.length != 4) return false;
            byte[] salt = Base64.getDecoder().decode(partes[2]);
            byte[] esperado = Base64.getDecoder().decode(partes[3]);
            byte[] calculado = derivar(senha, salt, Integer.parseInt(partes[1]));
            return MessageDigest.isEqual(esperado, calculado);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private byte[] derivar(String senha, byte[] salt, int iteracoes) {
        PBEKeySpec spec = new PBEKeySpec(senha.toCharArray(), salt, iteracoes, TAMANHO_CHAVE);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (java.security.GeneralSecurityException ex) {
            throw new IllegalStateException("Nao foi possivel proteger a senha", ex);
        } finally {
            spec.clearPassword();
        }
    }
}
