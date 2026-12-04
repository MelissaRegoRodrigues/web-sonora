package com.sonora.controller;

import com.sonora.model.EstadoProgresso;
import com.sonora.model.Progresso;
import com.sonora.model.Usuario;
import com.sonora.service.ProgressoService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/musicas/{musicaId}/progresso")
@RequiredArgsConstructor
public class ProgressoController {

    private final ProgressoService progressoService;

    @PutMapping
    public Progresso atualizar(@PathVariable String musicaId, @RequestParam EstadoProgresso estado,
                               @AuthenticationPrincipal Usuario usuario) {
        return progressoService.atualizar(musicaId, usuario.getId(), estado);
    }

    @GetMapping
    public List<Progresso> listar(@PathVariable String musicaId, @AuthenticationPrincipal Usuario usuario) {
        return progressoService.listarDaMusica(musicaId, usuario.getId());
    }

    @GetMapping("/usuario")
    public Progresso buscar(@PathVariable String musicaId, @AuthenticationPrincipal Usuario usuario) {
        return progressoService.buscar(musicaId, usuario.getId());
    }
}
