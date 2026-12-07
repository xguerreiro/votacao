# Mapa da entrega — HF-00: identidade e autorização

## Fases

| Fase | Entrega observável | Tasks | Depende de |
|---|---|---|---|
| F1 — Fundação de segurança | login emite JWT; base de usuário (bcrypt) + seed admin; filtro valida token (endpoints ainda permitAll) | TASK-001, TASK-002 | nenhuma |
| F2 — Autorização e revogação | endpoints exigem papel (401/403); logout/denylist; `UsuarioAutenticado` nos services; testes ajustados | TASK-003, TASK-004 | F1 |

## Checkpoints

| Checkpoint | Gate | Antes de qual fase | Obrigatório |
|---|---|---|---|
| CHK-001 | 1 | F1 | true |
| CHK-002 | 2 | F1 | true |

## Estratégia de verificação

- Por task: `mvn test -Dtest=<ClasseDeTeste>`
- Da entrega inteira: `mvn test`
- Baseline capturado em: ver `verification_baseline` no estado (capturado antes da TASK-001)

## Critério de conclusão

- Requisição sem JWT a endpoint protegido recebe 401; com papel insuficiente, 403; com papel suficiente, é permitida
- Login emite JWT assinado com papéis; logout coloca o `jti` na denylist e passa a recusar o token
- Seed cria exatamente um ADMINISTRADOR; não há endpoint anônimo de criação de usuário
- Segredo de senha só como bcrypt; chave do JWT lida de variável de ambiente
- `mvn test` verde, com os testes de integração autenticando

## Riscos da entrega

| Risco | Fase afetada | Mitigação |
|---|---|---|
| RISK-002 papel rebaixado vale até o token expirar | F2 | expiração curta + denylist no logout |
| RISK-003 custódia local de senha (LGPD) | F1 | bcrypt, sem log de senha, escopo mínimo |
| RISK-004 força bruta no login | F1 | follow-up de rate limit antes de produção |
