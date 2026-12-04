package com.sonora.exception;

/** Um campo inválido da requisição e o motivo. */
public record CampoErro(String campo, String mensagem) {
}
