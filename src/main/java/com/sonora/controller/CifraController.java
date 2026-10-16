package com.sonora.controller;

import com.sonora.model.Cifra;
import com.sonora.model.Musica;
import com.sonora.service.CifraService;
import lombok.RequiredArgsConstructor;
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
    public Musica adicionar(@PathVariable String musicaId, @RequestBody Cifra cifra) {
        return cifraService.adicionar(musicaId, cifra);
    }

    @PutMapping("/{cifraId}")
    public Musica editar(@PathVariable String musicaId, @PathVariable String cifraId, @RequestBody Cifra cifra) {
        return cifraService.editar(musicaId, cifraId, cifra);
    }

    @DeleteMapping("/{cifraId}")
    public Musica remover(@PathVariable String musicaId, @PathVariable String cifraId) {
        return cifraService.remover(musicaId, cifraId);
    }
}
