# Design — HF-00: identidade e autorização

## Problema

O repositório não tem autenticação nem autorização; todos os endpoints `/api/v1/pautas/**`
são anônimos e não há identidade para autorizar nem auditar as entregas HF-01/02/03.

## Abordagem escolhida

Spring Security stateless: um `JwtAuthFilter` (OncePerRequestFilter) valida o JWT de cada
requisição e popula o `SecurityContext`; `SecurityConfig` define as regras por papel. Um
`AuthController` expõe login/refresh/logout. Credenciais ficam numa tabela `usuario`
(bcrypt) com papéis; o logout grava o `jti` numa denylist até a expiração. A chave de
assinatura vem de variável de ambiente. Um componente `UsuarioAutenticado` injetável expõe
id + papéis aos services. Schema por migração Flyway, com seed do primeiro ADMINISTRADOR.

## Alternativas descartadas

| Alternativa | Descartada porque |
|---|---|
| Sessão server-side | default aprovado é stateless/JWT; denylist já cobre a revogação |
| IdP/AD externo | greenfield, sem IdP; Gate 1 aprovou base local |
| HTTP Basic | sem logout/revogação e envia credencial em toda requisição |

## Componentes afetados

| Componente | Caminho | Natureza da mudança |
|---|---|---|
| SecurityConfig | `src/main/java/br/com/coop/votacao/config/SecurityConfig.java` | novo |
| JwtAuthFilter | `src/main/java/br/com/coop/votacao/security/JwtAuthFilter.java` | novo |
| AuthController | `src/main/java/br/com/coop/votacao/controller/AuthController.java` | novo |
| Usuario + Papel + repo | `src/main/java/br/com/coop/votacao/entity/Usuario.java` | novo |
| TokenDenylist | `src/main/java/br/com/coop/votacao/security/TokenDenylist.java` | novo |
| Migração Flyway + seed admin | `src/main/resources/db/migration/` | novo |
| pom.xml (security, jjwt, flyway) | `pom.xml` | alterado |
| PautaController (autorização) | `src/main/java/br/com/coop/votacao/controller/PautaController.java` | alterado |
| Testes de integração (autenticar) | `src/test/java/br/com/coop/votacao/integration/VotacaoIntegrationTest.java` | alterado |

## Fluxo

```text
login(usuario,senha) -> verifica bcrypt -> emite JWT{sub=id, roles} 
requisição com Authorization: Bearer -> JwtAuthFilter valida assinatura+exp+denylist
  -> popula SecurityContext -> autorização por papel -> service lê UsuarioAutenticado
falha: sem/inválido -> 401 | papel insuficiente -> 403 | jti na denylist -> 401
logout -> grava jti na denylist até exp (insert-if-absent, idempotente)
```

## Estado e concorrência

- Quem escreve o quê: logout grava `jti` na denylist; mais nada escreve estado de sessão.
- Garantia de idempotência: denylist com `jti` como PK — logout repetido é no-op.
- Comportamento sob execução concorrente: o filtro só lê a denylist; sem corrida crítica.
- Entidade presa em estado intermediário: não — o token é stateless e a denylist é append.

## Observabilidade

- Como se percebe que funcionou: login 200 com token; acesso concedido conforme papel.
- Como se percebe que falhou: 401/403 registrados sem dado sensível no log.

## Riscos de projeto

| Risco | Probabilidade | Impacto | Mitigação |
|---|---|---|---|
| RISK-001 chave de assinatura vaza | baixa | alto | chave em variável de ambiente; nunca versionada |
| RISK-002 papel rebaixado vale até o token expirar | média | médio | expiração curta + denylist no logout (risco aceito, A-14) |
| RISK-003 custódia local de senha (LGPD) | média | alto | bcrypt, sem log de senha, escopo mínimo de dados (A-13) |
| RISK-004 força bruta no login | média | médio | follow-up de rate limit antes de produção (A-07) |
