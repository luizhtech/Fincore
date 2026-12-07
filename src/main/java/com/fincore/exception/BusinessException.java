package com.fincore.exception;

/**
 * Erro de regra de negócio: a requisição é válida no formato,
 * mas não faz sentido para a aplicação (ex.: período invertido).
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
