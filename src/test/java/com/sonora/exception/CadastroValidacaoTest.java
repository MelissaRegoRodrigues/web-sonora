package com.sonora.exception;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sonora.controller.UsuarioController;
import com.sonora.model.Usuario;
import com.sonora.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/** Não precisa de banco: sobe só o controller de cadastro com o GlobalExceptionHandler. */
class CadastroValidacaoTest {

    private final UsuarioService usuarioService = mock(UsuarioService.class);
    private final MockMvc mvc = MockMvcBuilders
            .standaloneSetup(new UsuarioController(usuarioService))
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

    @Test
    void cadastroSemSenhaRetorna400ComListaDeCampos() throws Exception {
        mvc.perform(post("/usuarios").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ana@email.com\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.campos[0].campo").value("senha"))
                .andExpect(jsonPath("$.campos[0].mensagem").value("Informe a senha"));
        verifyNoInteractions(usuarioService);
    }

    @Test
    void emailInvalidoRetorna400() throws Exception {
        mvc.perform(post("/usuarios").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"nao-e-email\",\"senha\":\"123456\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos[0].campo").value("email"));
    }

    @Test
    void jsonMalformadoRetorna400() throws Exception {
        mvc.perform(post("/usuarios").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void cadastroValidoRetorna201SemExporSenha() throws Exception {
        Usuario salvo = new Usuario();
        salvo.setId(7L);
        salvo.setEmail("ana@email.com");
        when(usuarioService.cadastrar(any())).thenReturn(salvo);

        mvc.perform(post("/usuarios").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ana@email.com\",\"senha\":\"123456\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.email").value("ana@email.com"))
                .andExpect(jsonPath("$.senha").doesNotExist());
    }

    @Test
    void emailDuplicadoRetorna409ComOValor() throws Exception {
        when(usuarioService.cadastrar(any()))
                .thenThrow(new ConflitoException("E-mail já cadastrado: ana@email.com"));

        mvc.perform(post("/usuarios").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ana@email.com\",\"senha\":\"123456\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value("E-mail já cadastrado: ana@email.com"));
    }
}
