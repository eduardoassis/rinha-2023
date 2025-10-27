package com.rinha.dto;

import com.rinha.domain.Pessoa;

import java.util.UUID;

public record PessoaResponse(
        UUID id,
        String apelido,
        String nome,
        String nascimento,
        String[] stack
) {
    public static PessoaResponse fromEntity(Pessoa pessoa) {
        // Converte string de stack de volta para array
        String[] stackArray = null;
        if (pessoa.getStack() != null && !pessoa.getStack().isEmpty()) {
            stackArray = pessoa.getStack().split(",");
        }

        return new PessoaResponse(
                pessoa.getId(),
                pessoa.getApelido(),
                pessoa.getNome(),
                pessoa.getNascimento(),
                stackArray
        );
    }
}