package com.rinha.dto;

import com.rinha.domain.Pessoa;

import java.time.LocalDate;
import java.util.UUID;

public record PessoaResponse(
        UUID id,
        String apelido,
        String nome,
        LocalDate nascimento,
        String[] stack
) {
    public static PessoaResponse fromEntity(Pessoa pessoa) {
        return new PessoaResponse(
                pessoa.getId(),
                pessoa.getApelido(),
                pessoa.getNome(),
                pessoa.getNascimento(),
                pessoa.getStack()
        );
    }
}