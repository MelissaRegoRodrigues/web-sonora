package com.sonora.controller;

import com.sonora.dto.ColecaoRequest;
import com.sonora.model.Colecao;
import com.sonora.model.Usuario;
import com.sonora.service.ColecaoService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ColecaoController {

    private final ColecaoService colecaoService;

    @PostMapping("/areas/{areaId}/colecoes")
    public ResponseEntity<Colecao> criar(@PathVariable Long areaId, @RequestBody @Valid ColecaoRequest dados,
                                         @AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(colecaoService.criar(areaId, usuario.getId(), dados));
    }

    @GetMapping("/areas/{areaId}/colecoes")
    public List<Colecao> listar(@PathVariable Long areaId, @AuthenticationPrincipal Usuario usuario) {
        return colecaoService.listar(areaId, usuario.getId());
    }

    @GetMapping("/colecoes/{id}")
    public Colecao buscar(@PathVariable String id, @AuthenticationPrincipal Usuario usuario) {
        return colecaoService.buscar(id, usuario.getId());
    }

    @PutMapping("/colecoes/{id}")
    public Colecao renomear(@PathVariable String id, @RequestBody @Valid ColecaoRequest dados,
                            @AuthenticationPrincipal Usuario usuario) {
        return colecaoService.renomear(id, usuario.getId(), dados);
    }

    @PutMapping("/colecoes/{id}/musicas/{musicaId}")
    public Colecao adicionarMusica(@PathVariable String id, @PathVariable String musicaId,
                                   @AuthenticationPrincipal Usuario usuario) {
        return colecaoService.adicionarMusica(id, musicaId, usuario.getId());
    }

    @DeleteMapping("/colecoes/{id}/musicas/{musicaId}")
    public Colecao removerMusica(@PathVariable String id, @PathVariable String musicaId,
                                 @AuthenticationPrincipal Usuario usuario) {
        return colecaoService.removerMusica(id, musicaId, usuario.getId());
    }

    @DeleteMapping("/colecoes/{id}")
    public ResponseEntity<Void> excluir(@PathVariable String id, @AuthenticationPrincipal Usuario usuario) {
        colecaoService.excluir(id, usuario.getId());
        return ResponseEntity.noContent().build();
    }
}
