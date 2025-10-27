package com.rinha.controller;

import com.rinha.dto.CreatePessoaRequest;
import com.rinha.dto.PessoaResponse;
import com.rinha.exception.ValidationException;
import com.rinha.service.PessoaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/pessoas")
public class PessoaController {

    private final PessoaService service;

    public PessoaController(PessoaService service) {
        this.service = service;
    }

    @PostMapping
    public Mono<ResponseEntity<Void>> criar(@Valid @RequestBody CreatePessoaRequest request) {
        return service.criar(request)
                .map(pessoa -> ResponseEntity
                        .created(URI.create("/pessoas/" + pessoa.getId()))
                        .build());
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<PessoaResponse>> buscarPorId(@PathVariable UUID id) {
        return service.buscarPorId(id)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @GetMapping
    public Mono<ResponseEntity<List<PessoaResponse>>> buscar(
            @RequestParam(name = "t", required = false) String termo) {

        // Se termo não informado, retorna 400
        if (termo == null || termo.isBlank()) {
            return Mono.error(new ValidationException("Parâmetro 't' é obrigatório"));
        }

        return service.buscarPorTermo(termo)
                .collectList()
                .map(ResponseEntity::ok);
    }
}

@RestController
class ContagemController {

    private final PessoaService service;

    public ContagemController(PessoaService service) {
        this.service = service;
    }

    @GetMapping("/contagem-pessoas")
    public Mono<String> contagem() {
        return service.contagem()
                .map(String::valueOf);
    }
}