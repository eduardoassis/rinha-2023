# Rinha de Backend 2023 Q3 - API Java

API desenvolvida para a Rinha de Backend 2023 Q3.

## Stack Técnica

- **Java 21** com Virtual Threads
- **Spring Boot 3.2** com WebFlux (Reactive)
- **PostgreSQL 16** com pg_trgm extension
- **R2DBC** para acesso reativo ao banco
- **Docker** e **Docker Compose**

## Arquitetura

- 2 instâncias da API (horizontal scaling)
- Nginx como load balancer (round-robin)
- PostgreSQL com otimizações para performance
- Total: 1.5 CPUs e 3GB RAM

## Performance

- Programação reativa (non-blocking I/O)
- Campo computed `busca_trgm` para busca full-text
- Índice GIST com trigram para buscas eficientes
- Connection pool otimizado

## Como Executar

### Pré-requisitos
- Docker e Docker Compose
- Imagem já está no Docker Hub: `eduardoassis/rinha-api:latest`

### Rodar localmente
```bash
docker-compose up -d
```

A API estará disponível em `http://localhost:9999`

### Build da imagem
```bash
./build.sh
```

### Push para Docker Hub
```bash
./push.sh
```

## Endpoints

| Endpoint | Método | Descrição |
|----------|--------|-----------|
| `/pessoas` | POST | Criar pessoa (retorna 201 + Location header) |
| `/pessoas/:id` | GET | Buscar pessoa por UUID |
| `/pessoas?t=termo` | GET | Busca full-text (apelido, nome, stack) |
| `/contagem-pessoas` | GET | Contagem total de pessoas |

## Validações

- **400**: JSON mal-formado, tipos incorretos
- **422**: Apelido duplicado, campos inválidos, stack inválida
- **404**: Pessoa não encontrada

## Autor

Eduardo Assis - https://github.com/eduardoassis