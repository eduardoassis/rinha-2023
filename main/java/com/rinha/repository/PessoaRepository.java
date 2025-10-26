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
     * Busca pessoas usando o campo gerado busca_trgm (apelido + nome + stack)
     * ILIKE para case-insensitive search
     * LIMIT 50 conforme especificação
     */
    @Query("SELECT id, apelido, nome, nascimento, stack " +
           "FROM pessoas " +
           "WHERE busca_trgm ILIKE '%' || :termo || '%' " +
           "LIMIT 50")
    Flux<Pessoa> buscarPorTermo(String termo);

    /**
     * Verifica se já existe uma pessoa com o apelido
     */
    Mono<Boolean> existsByApelido(String apelido);
}