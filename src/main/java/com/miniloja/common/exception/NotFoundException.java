package com.miniloja.common.exception;

/** Recurso não existe (ou não é do usuário) → 404. */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
