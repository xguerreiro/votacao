# Contexto do repositório — `api`

> Um arquivo por tema. Teto de 80 linhas. Arquivos `*.summary.md` são PROIBIDOS:
> o resumo vive na seção `## Resumo` deste arquivo.

## Resumo

Convenções do contrato HTTP: versionamento de rota, validação de entrada, tratamento de erro
centralizado e documentação OpenAPI. Carregue inteiro antes de criar ou alterar endpoint.

## Padrão: rota versionada `/api/v1`

- status: established
- evidência: `src/main/java/br/com/coop/votacao/controller/PautaController.java:23`
- descrição: todos os endpoints ficam sob `@RequestMapping("/api/v1/pautas")`; sub-recursos são aninhados (`/{id}/sessao`, `/{id}/votos`, `/{id}/resultado`).
- quando usar: ao adicionar qualquer endpoint — manter o prefixo de versão.

## Padrão: validação declarativa no request record

- status: established
- evidência: `src/main/java/br/com/coop/votacao/controller/request/RegistrarVotoRequest.java`
- descrição: a entrada é um `record` com Bean Validation (`@NotBlank`, `@Pattern`, `@NotNull`) e mensagens em PT-BR; o controller aplica `@Valid`. A violação é traduzida em 400 pelo handler.
- quando usar: toda entrada de endpoint — validar no DTO, não no service.

## Padrão: tratamento de erro centralizado

- status: established
- evidência: `src/main/java/br/com/coop/votacao/exception/GlobalExceptionHandler.java`
- descrição: `@RestControllerAdvice` mapeia exceções para status — `RecursoNaoEncontradoException`→404, `RegraNegocioException`→422, validação→400, JSON inválido→400, genérico→500 — sempre devolvendo `ErroResponse`. Controllers e services não tratam HTTP.
- quando usar: ao sinalizar erro, lançar a exceção de domínio certa em vez de montar status no service.

## Padrão: resposta de criação com `201` e `Location`

- status: established
- evidência: `src/main/java/br/com/coop/votacao/controller/PautaController.java:43`
- descrição: criação de recurso devolve `ResponseEntity.created(location)` com a URI do recurso; demais criações usam `HttpStatus.CREATED`.
- quando usar: endpoints `POST` que criam recurso.

## Padrão: documentação OpenAPI por operação

- status: established
- evidência: `src/main/java/br/com/coop/votacao/config/OpenApiConfig.java`
- descrição: cada endpoint tem `@Operation(summary=...)` do springdoc; o Swagger UI é configurado em `OpenApiConfig`.
- quando usar: ao adicionar endpoint — documentar com `@Operation`.
