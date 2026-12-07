# Contract Check — FEATURE-001 (HF-00)

## Superfície afetada

| Tipo | Identificação | Arquivo |
|---|---|---|
| API REST | todos os endpoints `/api/v1/pautas/**` passam a exigir autenticação | `src/main/java/br/com/coop/votacao/controller/PautaController.java` |
| API REST | novos endpoints de autenticação: `POST /api/v1/auth/login`, `/refresh`, `/logout` | (novo) `controller/AuthController.java` |
| schema de banco | novas tabelas: usuário (com hash bcrypt e papéis) e denylist de JWT revogado | (novo) migração Flyway |
| config | `SecurityFilterChain` + chave de assinatura do JWT via variável de ambiente | (novo) `config/SecurityConfig.java` |

## Antes × Depois

| Campo / elemento | Antes | Depois | Natureza |
|---|---|---|---|
| Endpoints `/api/v1/pautas/**` | acessíveis sem credencial | exigem JWT válido (401 sem, 403 sem papel) | semântica alterada |
| Autenticação | inexistente | `POST /api/v1/auth/login` emite JWT | adicionado |
| Persistência de identidade | inexistente | tabela de usuário + papéis + denylist | adicionado |

## Consumers encontrados

Comando de busca executado:

```bash
rg -n '@RestController|@RequestMapping|@PostMapping|@GetMapping|/api/v1|SecurityFilterChain|OncePerRequestFilter' src/main/java src/test/java --type java
```

| Consumer | Onde | Como usa | Impacto |
|---|---|---|---|
| VotacaoIntegrationTest | `src/test/java/br/com/coop/votacao/integration/VotacaoIntegrationTest.java` | chama `/api/v1/pautas/**` via MockMvc sem autenticar | requer ajuste |
| PautaController | `src/main/java/br/com/coop/votacao/controller/PautaController.java:23` | expõe os endpoints que passam a ser protegidos | requer ajuste (anotações de autorização) |
| consumidores externos (HTTP) | — | busca não encontrou cliente externo dos endpoints no repositório | nenhum |

## Compatibilidade

- Classificação: breaking
- Se breaking: endpoints hoje anônimos passam a exigir credencial — qualquer cliente anônimo atual (incluindo os testes de integração) deixa de funcionar sem autenticar.

## Versionamento e convivência

- Estratégia: sem janela de convivência — não há consumidor externo em produção (greenfield, premissa do Gate 1); os testes de integração são ajustados na própria entrega para autenticar.
- Prazo de remoção do antigo: imediato na entrada da auth; não há contrato anônimo a preservar.

## Decisão necessária

- Pergunta para o Gate 1: aprovar introduzir autenticação por JWT + autorização por papéis que torna **breaking** o acesso aos endpoints existentes, assumindo a custódia local de senhas (LGPD, achado A-13 da lente)?
- Checkpoint: CHK-001
