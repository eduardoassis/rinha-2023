package com.rinha.exception;

public class AppelidoDuplicadoException extends RuntimeException {
    public AppelidoDuplicadoException(String apelido) {
        super("Apelido já existe: " + apelido);
    }
}