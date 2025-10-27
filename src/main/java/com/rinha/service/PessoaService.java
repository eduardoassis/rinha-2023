package com.rinha.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rinha.domain.Pessoa;
import com.rinha.dto.CreatePessoaRequest;
import com.rinha.dto.PessoaResponse;
import com.rinha.exception.AppelidoDuplicadoException;
import com.rinha.exception.ValidationException;
import com.rinha.repository.PessoaRepository;
import io.lettuce.core.api.reactive.RedisReactiveCommands;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class PessoaService {

    private final PessoaRepository repository;
    private final RedisReactiveCommands<String, String> redis;
    private final ObjectMapper objectMapper;

    public PessoaService(PessoaRepository repository, RedisReactiveCommands<String, String> redis, ObjectMapper objectMapper) {
        this.repository = repository;
        this.redis = redis;
        this.objectMapper = objectMapper;
    }

    public Mono<Pessoa> criar(CreatePessoaRequest request) {
        // Validação minima - só checa nulos e formato
        if (request.stack() != null) {
            // Array vazio indica formato inválido (ex: "stack": "string" ou "stack": 123)
            if (request.stack().length == 0) {
                return Mono.error(new ValidationException("Stack inválida"));
            }

            for (String tech : request.stack()) {
                if (tech == null || tech.length() > 32) {
                    return Mono.error(new ValidationException("Stack inválida"));
                }
            }
        }

        // Converte stack array para string separada por vírgula
        String stackStr = (request.stack() != null && request.stack().length > 0)
                ? String.join(",", request.stack())
                : null;

        // Cria nova pessoa sem ID (deixa o banco gerar via DEFAULT gen_random_uuid())
        Pessoa pessoa = new Pessoa(
                null,  // ID será gerado pelo banco
                request.apelido(),
                request.nome(),
                request.nascimento().toString(),
                stackStr
        );

        // Tenta salvar e cacheia no Redis
        return repository.save(pessoa)
                .flatMap(saved -> {
                    PessoaResponse response = PessoaResponse.fromEntity(saved);
                    try {
                        String json = objectMapper.writeValueAsString(response);
                        return redis.setex("pessoa:" + saved.getId(), 300, json) // 5min cache
                                .thenReturn(saved);
                    } catch (JsonProcessingException e) {
                        return Mono.just(saved); // Ignora erro de cache
                    }
                })
                .onErrorMap(ex -> {
                    // Se erro de unique constraint, lança exceção customizada
                    if (ex.getMessage() != null &&
                        (ex.getMessage().contains("duplicate key") ||
                         ex.getMessage().contains("unique constraint"))) {
                        return new AppelidoDuplicadoException(request.apelido());
                    }
                    return ex;
                });
    }

    public Mono<PessoaResponse> buscarPorId(UUID id) {
        String cacheKey = "pessoa:" + id;

        return redis.get(cacheKey)
                .flatMap(json -> {
                    try {
                        PessoaResponse cached = objectMapper.readValue(json, PessoaResponse.class);
                        return Mono.just(cached);
                    } catch (JsonProcessingException e) {
                        return Mono.empty();
                    }
                })
                .switchIfEmpty(
                        repository.findById(id)
                                .map(PessoaResponse::fromEntity)
                                .flatMap(response -> {
                                    try {
                                        String json = objectMapper.writeValueAsString(response);
                                        return redis.setex(cacheKey, 300, json)
                                                .thenReturn(response);
                                    } catch (JsonProcessingException e) {
                                        return Mono.just(response);
                                    }
                                })
                );
    }

    public Flux<PessoaResponse> buscarPorTermo(String termo) {
        String cacheKey = "busca:" + termo;

        return redis.get(cacheKey)
                .flatMapMany(json -> {
                    try {
                        PessoaResponse[] cached = objectMapper.readValue(json, PessoaResponse[].class);
                        return Flux.fromArray(cached);
                    } catch (JsonProcessingException e) {
                        return Flux.empty();
                    }
                })
                .switchIfEmpty(
                        repository.buscarPorTermo(termo)
                                .map(PessoaResponse::fromEntity)
                                .collectList()
                                .flatMapMany(list -> {
                                    try {
                                        String json = objectMapper.writeValueAsString(list);
                                        return redis.setex(cacheKey, 20, json) // 20s cache para buscas
                                                .thenMany(Flux.fromIterable(list));
                                    } catch (JsonProcessingException e) {
                                        return Flux.fromIterable(list);
                                    }
                                })
                );
    }

    public Mono<Long> contagem() {
        return repository.count();
    }
}
