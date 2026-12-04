package com.sonora.exception;

/** Violacao de regra de negocio ou estado conflitante (HTTP 409). */
public class ConflitoException extends RuntimeException {

    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
