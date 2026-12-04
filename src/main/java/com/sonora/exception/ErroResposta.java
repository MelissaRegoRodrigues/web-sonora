package com.sonora.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.util.List;

/** Corpo padrão de todas as respostas de erro da API. */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ErroResposta(
        LocalDateTime timestamp,
        int status,
        String erro,
        String mensagem,
        String caminho,
        List<CampoErro> campos) {
}
