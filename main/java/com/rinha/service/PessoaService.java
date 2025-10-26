package com.rinha.service;

import com.rinha.domain.Pessoa;
import com.rinha.dto.CreatePessoaRequest;
import com.rinha.dto.PessoaResponse;
import com.rinha.exception.AppelidoDuplicadoException;
import com.rinha.exception.ValidationException;
import com.rinha.repository.PessoaRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Service
public class PessoaService {

    private final PessoaRepository repository;

    public PessoaService(PessoaRepository repository) {
        this.repository = repository;
    }

    public Mono<Pessoa> criar(CreatePessoaRequest request) {
        // Validação customizada de stack
        if (!request.hasValidStack()) {
            return Mono.error(new ValidationException("Stack inválida"));
        }

        // Cria nova pessoa com UUID gerado
        Pessoa pessoa = new Pessoa(
                UUID.randomUUID(),
                request.apelido(),
                request.nome(),
                request.nascimento(),
                request.stack()
        );

        // Tenta salvar - deixa o banco validar UNIQUE constraint
        return repository.save(pessoa)
                .onErrorMap(ex -> {
                    // Se erro de unique constraint, lança exceção customizada
                    if (ex.getMessage() != null &&
                        ex.getMessage().contains("duplicate key") ||
                        ex.getMessage().contains("unique constraint")) {
                        return new AppelidoDuplicadoException(request.apelido());
                    }
                    return ex;
                });
    }

    public Mono<PessoaResponse> buscarPorId(UUID id) {
        return repository.findById(id)
                .map(PessoaResponse::fromEntity);
    }

    public Flux<PessoaResponse> buscarPorTermo(String termo) {
        return repository.buscarPorTermo(termo)
                .map(PessoaResponse::fromEntity);
    }

    public Mono<Long> contagem() {
        return repository.count();
    }
}