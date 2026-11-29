package com.miniloja.shared.exception;

/** Regra de negócio violada (estoque insuficiente, transição inválida...) → 422. */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
