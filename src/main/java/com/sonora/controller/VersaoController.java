package com.sonora.controller;

import com.sonora.model.Musica;
import com.sonora.model.Usuario;
import com.sonora.service.VersaoService;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/musicas/{musicaId}/versoes")
@RequiredArgsConstructor
public class VersaoController {

    private final VersaoService versaoService;

    @PostMapping
    public ResponseEntity<Musica> adicionar(@PathVariable String musicaId, @RequestParam MultipartFile arquivo,
                                            @AuthenticationPrincipal Usuario usuario) throws IOException {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(versaoService.adicionar(musicaId, usuario.getId(), arquivo));
    }

    @DeleteMapping("/{versaoId}")
    public Musica remover(@PathVariable String musicaId, @PathVariable String versaoId,
                          @AuthenticationPrincipal Usuario usuario) throws IOException {
        return versaoService.remover(musicaId, versaoId, usuario.getId());
    }
}
