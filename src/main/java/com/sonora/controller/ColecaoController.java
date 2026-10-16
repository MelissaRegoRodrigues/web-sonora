package com.sonora.controller;

import com.sonora.model.Colecao;
import com.sonora.service.ColecaoService;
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
public class ColecaoController {

    private final ColecaoService colecaoService;

    @PostMapping("/areas/{areaId}/colecoes")
    public Colecao criar(@PathVariable Long areaId, @RequestBody Colecao colecao) {
        return colecaoService.criar(areaId, colecao);
    }

    @GetMapping("/areas/{areaId}/colecoes")
    public List<Colecao> listar(@PathVariable Long areaId) {
        return colecaoService.listar(areaId);
    }

    @GetMapping("/colecoes/{id}")
    public Colecao buscar(@PathVariable String id) {
        return colecaoService.buscar(id);
    }

    @PutMapping("/colecoes/{id}")
    public Colecao renomear(@PathVariable String id, @RequestParam String titulo) {
        return colecaoService.renomear(id, titulo);
    }

    @PutMapping("/colecoes/{id}/musicas/{musicaId}")
    public Colecao adicionarMusica(@PathVariable String id, @PathVariable String musicaId) {
        return colecaoService.adicionarMusica(id, musicaId);
    }

    @DeleteMapping("/colecoes/{id}/musicas/{musicaId}")
    public Colecao removerMusica(@PathVariable String id, @PathVariable String musicaId) {
        return colecaoService.removerMusica(id, musicaId);
    }

    @DeleteMapping("/colecoes/{id}")
    public void excluir(@PathVariable String id) {
        colecaoService.excluir(id);
    }
}
