# Estratégia de PRs — HF-00: identidade e autorização

## PRs planejados

| PR | Tasks | O que torna revisável sozinho | Ordem de merge |
|---|---|---|---|
| PR-001 | TASK-001, TASK-002, TASK-003 | introduz a infraestrutura de auth e o login com endpoints ainda em permitAll — não quebra ninguém, revisa-se o mecanismo isolado | 1 |
| PR-002 | TASK-004, TASK-005 | ativa a autorização por papel, o logout/denylist e ajusta os testes — o breaking fica concentrado e revisável junto com os testes que o cobrem | 2 |

## Ordem de merge e motivo

- PR-001 antes de PR-002 porque PR-002 usa o `JwtAuthFilter`, o `UsuarioAutenticado` e a base de usuários introduzidos no PR-001.

## Compatibilidade entre PRs

- O repositório fica funcional entre os merges: sim — após PR-001 a auth existe mas os endpoints seguem em permitAll; o acesso anônimo só é cortado no PR-002, junto com os testes ajustados.
- Feature flag ou caminho desligado: não há flag; o corte do acesso anônimo (breaking) é concentrado no PR-002 em vez de espalhado.

## Dependência externa

| PR | Depende de | Tipo |
|---|---|---|
| PR-002 | migração Flyway do PR-001 aplicada | bloqueante |
