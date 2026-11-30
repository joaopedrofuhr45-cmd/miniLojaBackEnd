package com.miniloja.shared.exception;

/** Credenciais inválidas → 401. */
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}
