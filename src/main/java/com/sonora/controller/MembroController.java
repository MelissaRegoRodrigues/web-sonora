package com.sonora.controller;

import com.sonora.model.Membro;
import com.sonora.model.Papel;
import com.sonora.model.Usuario;
import com.sonora.service.MembroService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/areas/{areaId}/membros")
@RequiredArgsConstructor
public class MembroController {

    private final MembroService membroService;

    @GetMapping
    public List<Membro> listar(@PathVariable Long areaId, @AuthenticationPrincipal Usuario usuario) {
        return membroService.listar(areaId, usuario.getId());
    }

    @PutMapping("/{usuarioId}/papel")
    public Membro alterarPapel(@PathVariable Long areaId, @PathVariable Long usuarioId,
                               @RequestParam Papel papel, @AuthenticationPrincipal Usuario solicitante) {
        return membroService.alterarPapel(areaId, usuarioId, papel, solicitante.getId());
    }

    @DeleteMapping("/{usuarioId}")
    public ResponseEntity<Void> remover(@PathVariable Long areaId, @PathVariable Long usuarioId,
                                        @AuthenticationPrincipal Usuario solicitante) {
        membroService.remover(areaId, usuarioId, solicitante.getId());
        return ResponseEntity.noContent().build();
    }
}
