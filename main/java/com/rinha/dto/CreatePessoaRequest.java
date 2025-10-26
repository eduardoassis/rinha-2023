package com.rinha.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreatePessoaRequest(
        @NotBlank(message = "apelido é obrigatório")
        @Size(max = 32, message = "apelido deve ter no máximo 32 caracteres")
        String apelido,

        @NotBlank(message = "nome é obrigatório")
        @Size(max = 100, message = "nome deve ter no máximo 100 caracteres")
        String nome,

        @NotNull(message = "nascimento é obrigatório")
        LocalDate nascimento,

        @JsonProperty("stack")
        String[] stack
) {
    // Validação customizada para stack
    public boolean hasValidStack() {
        if (stack == null) {
            return true; // stack é opcional
        }

        // Verifica se cada elemento do array tem no máximo 32 caracteres
        for (String tech : stack) {
            if (tech == null || tech.isBlank() || tech.length() > 32) {
                return false;
            }
        }
        return true;
    }
}