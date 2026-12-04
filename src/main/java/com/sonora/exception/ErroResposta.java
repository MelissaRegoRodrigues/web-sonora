package com.sonora.exception;

import java.time.LocalDateTime;

/** Corpo padrao de todas as respostas de erro da API. */
public record ErroResposta(
        LocalDateTime timestamp,
        int status,
        String erro,
        String mensagem,
        String caminho) {
}
