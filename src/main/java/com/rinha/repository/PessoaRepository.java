package com.rinha.repository;

import com.rinha.domain.Pessoa;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public interface PessoaRepository extends R2dbcRepository<Pessoa, UUID> {

    /**
     * Busca pessoas usando coluna busca_trgm generated
     * Usa índice GIST otimizado com SIGLEN=64
     * LIMIT 50 conforme especificação
     */
    @Query("SELECT id, apelido, nome, nascimento, stack " +
           "FROM pessoas " +
           "WHERE busca_trgm LIKE '%' || LOWER(:termo) || '%' " +
           "LIMIT 50")
    Flux<Pessoa> buscarPorTermo(String termo);

    /**
     * Verifica se já existe uma pessoa com o apelido
     */
    Mono<Boolean> existsByApelido(String apelido);
}