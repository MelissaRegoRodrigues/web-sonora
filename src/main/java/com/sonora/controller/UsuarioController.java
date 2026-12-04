package com.sonora.controller;

import com.sonora.dto.CadastroRequest;
import com.sonora.dto.UsuarioResponse;
import com.sonora.model.Usuario;
import com.sonora.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @PostMapping
    public ResponseEntity<UsuarioResponse> cadastrar(@RequestBody @Valid CadastroRequest dados) {
        Usuario usuario = usuarioService.cadastrar(dados);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new UsuarioResponse(usuario.getId(), usuario.getEmail()));
    }
}
