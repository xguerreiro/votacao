# Votação API

API REST em Java e Spring Boot para gerenciar pautas de assembleia, sessões de votação e apuração de resultados.

## Sumário

- **Stack:** Java 21, Spring Boot 4.0.7, Spring Data JPA, PostgreSQL 16, Docker Compose, JUnit 5, Mockito e springdoc-openapi.
- **Persistência:** PostgreSQL em container. Pautas, sessões e votos são persistidos e não são perdidos com o restart da aplicação.
- **Documentação:** Swagger UI em `http://localhost:8080/swagger-ui.html`, OpenAPI JSON em `/v3/api-docs`.
- **Actuator:** `/actuator/health`, `/actuator/info`, `/actuator/metrics`.

## Como executar - necesária prévia instalação do Docker

### Opção 1 — Docker Compose (recomendado)

```bash
docker compose up --build
```

Aguarde a mensagem `Started VotacaoApiApplication`. A API estará em `http://localhost:8080`.

### Opção 2 — Local + Postgres em container

```bash
docker compose up -d db
mvn spring-boot:run
```

### Rodar os testes

```bash
mvn test
```

Testes de integração usam H2 em memória (perfil `test`), então não precisam do Postgres.

## Endpoints principais (v1)


| Método | Path                                   | Descrição                                        |
|-------:|----------------------------------------|--------------------------------------------------|
| POST   | `/api/v1/pautas`                       | Cadastra nova pauta                              |
| GET    | `/api/v1/pautas/{id}`                  | Detalha uma pauta                                |
| POST   | `/api/v1/pautas/{id}/sessao`           | Abre sessão de votação (default: 1 minuto)       |
| POST   | `/api/v1/pautas/{id}/votos`            | Registra voto (`SIM` ou `NAO`)                   |
| GET    | `/api/v1/pautas/{id}/resultado`        | Contabiliza e retorna o resultado                |

### Exemplo — fluxo completo

# 1. Criar pauta
curl -X POST http://localhost:8080/api/v1/pautas \
  -H 'Content-Type: application/json' \
  -d '{"titulo":"Aprovar novo estatuto","descricao":"Revisao 2026"}'

# 2. Abrir sessão por 5 minutos (omitir corpo usa default de 1 minuto)
curl -X POST http://localhost:8080/api/v1/pautas/1/sessao \
  -H 'Content-Type: application/json' \
  -d '{"duracaoMinutos":5}'

# 3. Votar
curl -X POST http://localhost:8080/api/v1/pautas/1/votos \
  -H 'Content-Type: application/json' \
  -d '{"cpfAssociado":"12345678901","opcao":"SIM"}'

# 4. Consultar resultado
curl http://localhost:8080/api/v1/pautas/1/resultado


## Códigos HTTP e erros

| Cenário                              | Status |
|--------------------------------------|--------|
| Recurso criado (pauta, sessão, voto) | 201    |
| Payload inválido                     | 400    |
| Pauta ou sessão inexistente          | 404    |
| Regras gerais de negócio             | 422    |
| Erro interno                         | 500    |

Todos os erros retornam JSON no formato:

```json
{
  "timestamp": "2026-07-17T11:04:28.451446087",
  "status": 404,
  "mensagem": "Pauta não encontrada: id= 9999"
}
```

## Configuração via variáveis de ambiente

| Variável                  | Default                              | Descrição                                |
|---------------------------|--------------------------------------|------------------------------------------|
| `DB_HOST`                 | `localhost`                          | Host do Postgres                         |
| `DB_PORT`                 | `5432`                               | Porta do Postgres                        |
| `DB_NAME`                 | `votacao`                            | Nome do banco                            |
| `DB_USER`                 | `votacao`                            | Usuário                                  |
| `DB_PASSWORD`             | `votacao`                            | Senha                                    |
| `SERVER_PORT`             | `8080`                               | Porta da API                             |
| `APP_USER_INFO_ENABLED`   | `false`                              | Liga integração externa de CPF           |
| `APP_USER_INFO_URL`       | `https://user-info.herokuapp.com`    | Base URL configurável do serviço externo |
| `LOG_LEVEL`               | `INFO`                               | Nível de log dos pacotes da aplicação    |


## Decisões de projeto

- **Versionamento por caminho** (`/api/v1/...`), facilita CDN, gateway e facilidade de convivência com v2 em produção.
- **Records para DTOs** — imutáveis, concisos, e evitam getters/setters boilerplate.
- **RestControllerAdvice** — um único ponto de tradução de exceções em JSON padronizado.
- **Transactional(readOnly = true)** POSTGRES otimiza a execução de query quando sabe de antemão que nenhuma escrita vai acontecer..
- **ddl-auto: update** por simplicidade do desafio. Em produção o ideal é ter versionamento de schema, seja em flyway ou numa pipeline própria de BD.
- **Testes unitários com Mockito** para regras de negócio + **integração `@SpringBootTest`+MockMvc** com H2 em memória para o fluxo ponta a ponta. Cobrem os cenários felizes e todos os principais erros (404, 422, 400).
- **Constraints de banco** em produção incluiria UK para controles de sessão e voto.

## Teste de Performance (não implementado)

Por restrição de tempo o teste não foi implementado, mas eu utilizaria o framework k6 https://k6.io, nele é possível escrever cenários com javaScript e conseguimos plugar facilmente em CI.

Como eu faria? 
Simularia uma assembléia real onde os votos não chegam de uma vez, mas com crescimento gradual, um pico e queda na linha do tempo.
Na linha do tempo subiria até 100 usuários virtuais em 30seg, iria a 500 por 1 min (pico) e reduziria a zero em 30seg.

Definiria thesholds como critério de sucesso
- p95 abaixo de 200ms.
- taxa de erro abaixo de 1%

Implementação
- Cada iteração enviaria um `POST /api/v1/pautas/{id}/votos` com voto
  aleatório (SIM/NAO);
- Cada requisição geraria um CPF aleatório para não colidir com votos anteriores.
  Respostas 422 (colisão ocasional de CPF) seriam tratadas como válidas, já que representam a regra de negócio funcionando;

**Execução prevista:**
````
  docker compose up -d
  k6 run --env PAUTA_ID=1 performance/votacao-load-test.js
````
