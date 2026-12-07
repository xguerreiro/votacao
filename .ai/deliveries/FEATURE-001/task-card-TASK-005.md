# TASK-005 — logout e denylist de revogação de token

## Objetivo

Permitir logout que coloca o `jti` do JWT numa denylist e passa a recusar o token revogado.

## Arquivos permitidos

- `src/main/java/br/com/coop/votacao/security/TokenDenylist.java`
- `src/main/java/br/com/coop/votacao/security/JwtAuthFilter.java`
- `src/main/java/br/com/coop/votacao/controller/AuthController.java`
- `src/main/resources/db/migration/V3__token_denylist.sql`
- `src/test/java/br/com/coop/votacao/auth/AuthRevocationTest.java`

## Fora de escopo

- Proteção a força bruta / rate limit no login (follow-up obrigatório antes de produção)
- Refresh token com rotação (pode ser follow-up se não couber aqui)

## Critérios de aceite

- após logout, o mesmo JWT reapresentado antes de expirar recebe 401 — observável por: `AuthRevocationTest::jwtAposLogoutRecebe401`
- logout do mesmo token duas vezes é idempotente (sem erro) — observável por: `AuthRevocationTest::logoutEhIdempotente`

## Comando de verificação

```bash
mvn test -Dtest=AuthRevocationTest
```

## Orçamento de diff esperado

- nível da mudança: `5`
- arquivos previstos: `5`

## Dependências

- `TASK-004` — integra-se à cadeia de segurança já ativa

## Definition of Ready

- [x] objetivo cabe em uma frase
- [x] arquivos permitidos em lista fechada
- [x] critérios de aceite observáveis por comando
- [x] checkpoints obrigatórios aprovados
