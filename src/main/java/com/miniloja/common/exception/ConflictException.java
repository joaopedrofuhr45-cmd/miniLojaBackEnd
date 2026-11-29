package com.miniloja.common.exception;

/** Conflito de estado (e-mail já cadastrado, categoria com produtos) → 409. */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
