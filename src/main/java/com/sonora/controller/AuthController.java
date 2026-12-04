package com.sonora.controller;

import com.sonora.dto.LoginRequest;
import com.sonora.dto.LoginResponse;
import com.sonora.model.Usuario;
import com.sonora.security.TokenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;

    /** Credenciais erradas viram BadCredentialsException, tratada no GlobalExceptionHandler (401). */
    @PostMapping("/login")
    public LoginResponse login(@RequestBody @Valid LoginRequest dados) {
        Authentication autenticacao = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dados.email().trim().toLowerCase(), dados.senha()));
        Usuario usuario = (Usuario) autenticacao.getPrincipal();
        return new LoginResponse(tokenService.gerar(usuario), usuario.getId(), usuario.getEmail());
    }
}
