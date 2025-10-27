package com.rinha.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebInputException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 400 - Bad Request
     * JSON mal-formado, tipos errados (ex: "nome": 1 em vez de string)
     */
    @ExceptionHandler({
            ServerWebInputException.class,
            HttpMessageNotReadableException.class
    })
    public ResponseEntity<Void> handleBadRequest(Exception ex) {
        return ResponseEntity.badRequest().build();
    }

    /**
     * 400 - Bad Request
     * Validações do Bean Validation (@NotBlank, @Size, etc)
     */
    @ExceptionHandler(WebExchangeBindException.class)
    public ResponseEntity<Void> handleValidationErrors(WebExchangeBindException ex) {
        return ResponseEntity.badRequest().build();
    }

    /**
     * 400 - Bad Request
     * Apelido duplicado
     */
    @ExceptionHandler(AppelidoDuplicadoException.class)
    public ResponseEntity<Void> handleAppelidoDuplicado(AppelidoDuplicadoException ex) {
        return ResponseEntity.badRequest().build();
    }

    /**
     * 400 - Bad Request
     * Validações customizadas (stack inválida, termo vazio, etc)
     */
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<Void> handleValidation(ValidationException ex) {
        return ResponseEntity.badRequest().build();
    }

    /**
     * 500 - Internal Server Error
     * Qualquer erro não tratado
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Void> handleGenericError(Exception ex) {
        // Log detalhado para debug
        System.err.println("ERRO 500: " + ex.getClass().getName() + " - " + ex.getMessage());
        ex.printStackTrace();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }
}