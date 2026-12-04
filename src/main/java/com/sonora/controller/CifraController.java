package com.sonora.controller;

import com.sonora.dto.CifraRequest;
import com.sonora.model.Musica;
import com.sonora.model.Usuario;
import com.sonora.service.CifraService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/musicas/{musicaId}/cifras")
@RequiredArgsConstructor
public class CifraController {

    private final CifraService cifraService;

    @PostMapping
    public ResponseEntity<Musica> adicionar(@PathVariable String musicaId, @RequestBody @Valid CifraRequest dados,
                                            @AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cifraService.adicionar(musicaId, usuario.getId(), dados));
    }

    @PutMapping("/{cifraId}")
    public Musica editar(@PathVariable String musicaId, @PathVariable String cifraId,
                         @RequestBody @Valid CifraRequest dados, @AuthenticationPrincipal Usuario usuario) {
        return cifraService.editar(musicaId, cifraId, usuario.getId(), dados);
    }

    @DeleteMapping("/{cifraId}")
    public Musica remover(@PathVariable String musicaId, @PathVariable String cifraId,
                          @AuthenticationPrincipal Usuario usuario) {
        return cifraService.remover(musicaId, cifraId, usuario.getId());
    }
}
