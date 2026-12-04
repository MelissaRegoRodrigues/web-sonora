package com.sonora.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sonora.model.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class TokenServiceTest {

    private TokenService criar(String segredo, long horas) {
        TokenService service = new TokenService();
        ReflectionTestUtils.setField(service, "segredo", segredo);
        ReflectionTestUtils.setField(service, "expiracaoHoras", horas);
        return service;
    }

    private Usuario usuario() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setEmail("ana@email.com");
        return usuario;
    }

    @Test
    void tokenGeradoEhValidadoEDevolveOEmail() {
        TokenService service = criar("segredo-de-teste-com-mais-de-32-caracteres", 2);
        String token = service.gerar(usuario());
        assertEquals("ana@email.com", service.validar(token).orElseThrow());
    }

    @Test
    void tokenAdulteradoOuDeOutroSegredoEhRejeitado() {
        String token = criar("segredo-de-teste-com-mais-de-32-caracteres", 2).gerar(usuario());
        assertTrue(criar("outro-segredo-completamente-diferente-123456", 2).validar(token).isEmpty());
        assertTrue(criar("segredo-de-teste-com-mais-de-32-caracteres", 2).validar(token + "x").isEmpty());
        assertTrue(criar("segredo-de-teste-com-mais-de-32-caracteres", 2).validar("lixo").isEmpty());
    }

    @Test
    void tokenExpiradoEhRejeitado() {
        TokenService service = criar("segredo-de-teste-com-mais-de-32-caracteres", -1);
        assertTrue(service.validar(service.gerar(usuario())).isEmpty());
    }
}
