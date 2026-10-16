package com.sonora.controller;

import com.sonora.model.Musica;
import com.sonora.service.MusicaService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class MusicaController {

    private final MusicaService musicaService;

    @PostMapping("/areas/{areaId}/musicas")
    public Musica cadastrar(@PathVariable Long areaId, @RequestParam Long usuarioId, @RequestBody Musica musica) {
        return musicaService.cadastrar(areaId, usuarioId, musica);
    }

    @GetMapping("/areas/{areaId}/musicas")
    public List<Musica> listar(@PathVariable Long areaId, @RequestParam Long usuarioId) {
        return musicaService.listar(areaId, usuarioId);
    }

    @GetMapping("/musicas/{id}")
    public Musica buscar(@PathVariable String id) {
        return musicaService.buscar(id);
    }

    @PutMapping("/musicas/{id}")
    public Musica atualizar(@PathVariable String id, @RequestBody Musica musica) {
        return musicaService.atualizar(id, musica);
    }

    @PutMapping("/musicas/{id}/letra")
    public Musica atualizarLetra(@PathVariable String id, @RequestBody String letra) {
        return musicaService.atualizarLetra(id, letra);
    }

    @PutMapping("/musicas/{id}/privacidade")
    public Musica alterarPrivacidade(@PathVariable String id, @RequestParam Long usuarioId,
                                     @RequestParam boolean publica) {
        return musicaService.alterarPrivacidade(id, usuarioId, publica);
    }

    @DeleteMapping("/musicas/{id}")
    public void remover(@PathVariable String id) {
        musicaService.remover(id);
    }
}
