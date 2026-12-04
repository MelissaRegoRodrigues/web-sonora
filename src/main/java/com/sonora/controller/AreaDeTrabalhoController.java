package com.sonora.controller;

import com.sonora.dto.AreaRequest;
import com.sonora.model.AreaDeTrabalho;
import com.sonora.model.Membro;
import com.sonora.model.Usuario;
import com.sonora.service.AreaDeTrabalhoService;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/areas")
@RequiredArgsConstructor
public class AreaDeTrabalhoController {

    private final AreaDeTrabalhoService areaDeTrabalhoService;

    @PostMapping
    public ResponseEntity<AreaDeTrabalho> criar(@RequestBody @Valid AreaRequest dados,
                                                @AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(areaDeTrabalhoService.criar(dados, usuario.getId()));
    }

    @GetMapping
    public List<AreaDeTrabalho> listar(@AuthenticationPrincipal Usuario usuario) {
        return areaDeTrabalhoService.listarDoUsuario(usuario.getId());
    }

    @GetMapping("/{id}")
    public AreaDeTrabalho buscar(@PathVariable Long id, @AuthenticationPrincipal Usuario usuario) {
        return areaDeTrabalhoService.buscar(id, usuario.getId());
    }

    @PostMapping("/entrar")
    public ResponseEntity<Membro> entrar(@RequestParam String codigoAcesso,
                                         @AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(areaDeTrabalhoService.entrar(codigoAcesso, usuario.getId()));
    }

    @PutMapping("/{id}")
    public AreaDeTrabalho atualizar(@PathVariable Long id, @RequestBody @Valid AreaRequest dados,
                                    @AuthenticationPrincipal Usuario usuario) {
        return areaDeTrabalhoService.atualizar(id, dados, usuario.getId());
    }

    @PutMapping("/{id}/codigo")
    public AreaDeTrabalho regenerarCodigo(@PathVariable Long id, @AuthenticationPrincipal Usuario usuario) {
        return areaDeTrabalhoService.regenerarCodigo(id, usuario.getId());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id, @RequestParam boolean confirmado,
                                        @AuthenticationPrincipal Usuario usuario) {
        areaDeTrabalhoService.excluir(id, usuario.getId(), confirmado);
        return ResponseEntity.noContent().build();
    }
}
