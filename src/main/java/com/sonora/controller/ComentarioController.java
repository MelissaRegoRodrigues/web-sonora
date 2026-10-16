package com.sonora.controller;

import com.sonora.model.Comentario;
import com.sonora.model.Musica;
import com.sonora.service.ComentarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/musicas/{musicaId}/versoes/{versaoId}/comentarios")
@RequiredArgsConstructor
public class ComentarioController {

    private final ComentarioService comentarioService;

    @PostMapping
    public Musica adicionar(@PathVariable String musicaId, @PathVariable String versaoId,
                            @RequestParam Long autorId, @RequestBody Comentario comentario) {
        return comentarioService.adicionar(musicaId, versaoId, autorId, comentario);
    }

    @PutMapping("/{comentarioId}")
    public Musica editar(@PathVariable String musicaId, @PathVariable String versaoId,
                         @PathVariable String comentarioId, @RequestParam Long autorId,
                         @RequestBody Comentario comentario) {
        return comentarioService.editar(musicaId, versaoId, comentarioId, autorId, comentario);
    }

    @DeleteMapping("/{comentarioId}")
    public Musica remover(@PathVariable String musicaId, @PathVariable String versaoId,
                          @PathVariable String comentarioId, @RequestParam Long autorId) {
        return comentarioService.remover(musicaId, versaoId, comentarioId, autorId);
    }
}
