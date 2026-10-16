package com.sonora.controller;

import com.sonora.model.AreaDeTrabalho;
import com.sonora.model.Membro;
import com.sonora.service.AreaDeTrabalhoService;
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
@RequestMapping("/areas")
@RequiredArgsConstructor
public class AreaDeTrabalhoController {

    private final AreaDeTrabalhoService areaDeTrabalhoService;

    @PostMapping
    public AreaDeTrabalho criar(@RequestBody AreaDeTrabalho area, @RequestParam Long usuarioId) {
        return areaDeTrabalhoService.criar(area, usuarioId);
    }

    @GetMapping
    public List<AreaDeTrabalho> listar(@RequestParam Long usuarioId) {
        return areaDeTrabalhoService.listarDoUsuario(usuarioId);
    }

    @GetMapping("/{id}")
    public AreaDeTrabalho buscar(@PathVariable Long id) {
        return areaDeTrabalhoService.buscar(id);
    }

    @PostMapping("/entrar")
    public Membro entrar(@RequestParam String codigoAcesso, @RequestParam Long usuarioId) {
        return areaDeTrabalhoService.entrar(codigoAcesso, usuarioId);
    }

    @PutMapping("/{id}")
    public AreaDeTrabalho atualizar(@PathVariable Long id, @RequestBody AreaDeTrabalho area,
                                    @RequestParam Long usuarioId) {
        return areaDeTrabalhoService.atualizar(id, area, usuarioId);
    }

    @PutMapping("/{id}/codigo")
    public AreaDeTrabalho regenerarCodigo(@PathVariable Long id, @RequestParam Long usuarioId) {
        return areaDeTrabalhoService.regenerarCodigo(id, usuarioId);
    }

    @DeleteMapping("/{id}")
    public void excluir(@PathVariable Long id, @RequestParam Long usuarioId, @RequestParam boolean confirmado) {
        areaDeTrabalhoService.excluir(id, usuarioId, confirmado);
    }
}
