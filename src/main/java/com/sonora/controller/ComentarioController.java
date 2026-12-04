package com.sonora.controller;

import com.sonora.dto.ComentarioRequest;
import com.sonora.model.Musica;
import com.sonora.model.Usuario;
import com.sonora.service.ComentarioService;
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
@RequestMapping("/musicas/{musicaId}/versoes/{versaoId}/comentarios")
@RequiredArgsConstructor
public class ComentarioController {

    private final ComentarioService comentarioService;

    @PostMapping
    public ResponseEntity<Musica> adicionar(@PathVariable String musicaId, @PathVariable String versaoId,
                                            @RequestBody @Valid ComentarioRequest dados,
                                            @AuthenticationPrincipal Usuario autor) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(comentarioService.adicionar(musicaId, versaoId, autor.getId(), dados));
    }

    @PutMapping("/{comentarioId}")
    public Musica editar(@PathVariable String musicaId, @PathVariable String versaoId,
                         @PathVariable String comentarioId, @RequestBody @Valid ComentarioRequest dados,
                         @AuthenticationPrincipal Usuario autor) {
        return comentarioService.editar(musicaId, versaoId, comentarioId, autor.getId(), dados);
    }

    @DeleteMapping("/{comentarioId}")
    public Musica remover(@PathVariable String musicaId, @PathVariable String versaoId,
                          @PathVariable String comentarioId, @AuthenticationPrincipal Usuario autor) {
        return comentarioService.remover(musicaId, versaoId, comentarioId, autor.getId());
    }
}
