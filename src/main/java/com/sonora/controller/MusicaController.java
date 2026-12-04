package com.sonora.controller;

import com.sonora.dto.MusicaRequest;
import com.sonora.model.Musica;
import com.sonora.model.Usuario;
import com.sonora.service.MusicaService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class MusicaController {

    private final MusicaService musicaService;

    @PostMapping("/areas/{areaId}/musicas")
    public ResponseEntity<Musica> cadastrar(@PathVariable Long areaId, @RequestBody @Valid MusicaRequest dados,
                                            @AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(musicaService.cadastrar(areaId, usuario.getId(), dados));
    }

    @GetMapping("/areas/{areaId}/musicas")
    public List<Musica> listar(@PathVariable Long areaId, @AuthenticationPrincipal Usuario usuario) {
        return musicaService.listar(areaId, usuario.getId());
    }

    @GetMapping("/musicas/{id}")
    public Musica buscar(@PathVariable String id, @AuthenticationPrincipal Usuario usuario) {
        return musicaService.buscarComAcesso(id, usuario.getId());
    }

    @PutMapping("/musicas/{id}")
    public Musica atualizar(@PathVariable String id, @RequestBody @Valid MusicaRequest dados,
                            @AuthenticationPrincipal Usuario usuario) {
        return musicaService.atualizar(id, usuario.getId(), dados);
    }

    @PutMapping("/musicas/{id}/letra")
    public Musica atualizarLetra(@PathVariable String id, @RequestBody(required = false) String letra,
                                 @AuthenticationPrincipal Usuario usuario) {
        return musicaService.atualizarLetra(id, usuario.getId(), letra);
    }

    @PutMapping("/musicas/{id}/privacidade")
    public Musica alterarPrivacidade(@PathVariable String id, @RequestParam boolean publica,
                                     @AuthenticationPrincipal Usuario usuario) {
        return musicaService.alterarPrivacidade(id, usuario.getId(), publica);
    }

    @DeleteMapping("/musicas/{id}")
    public ResponseEntity<Void> remover(@PathVariable String id, @AuthenticationPrincipal Usuario usuario) {
        musicaService.remover(id, usuario.getId());
        return ResponseEntity.noContent().build();
    }
}
