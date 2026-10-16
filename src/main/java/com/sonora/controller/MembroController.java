package com.sonora.controller;

import com.sonora.model.Membro;
import com.sonora.model.Papel;
import com.sonora.service.MembroService;
import java.util.List;
import lombok.RequiredArgsConstructor;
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
    public List<Membro> listar(@PathVariable Long areaId) {
        return membroService.listar(areaId);
    }

    @PutMapping("/{usuarioId}/papel")
    public Membro alterarPapel(@PathVariable Long areaId, @PathVariable Long usuarioId,
                               @RequestParam Papel papel, @RequestParam Long solicitanteId) {
        return membroService.alterarPapel(areaId, usuarioId, papel, solicitanteId);
    }

    @DeleteMapping("/{usuarioId}")
    public void remover(@PathVariable Long areaId, @PathVariable Long usuarioId,
                        @RequestParam Long solicitanteId) {
        membroService.remover(areaId, usuarioId, solicitanteId);
    }
}
