# Aprovações humanas — FEATURE-001

> **Consolidado de artefatos do formato anterior à v2.0.0** por `.ai/lint/migrate-artifacts.py`:
> `human-checkpoint-CHK-001.md`
> `human-checkpoint-CHK-002.md`
> Nenhum conteúdo de seção foi reescrito. O que mudou é o arquivo em que cada
> seção mora. Ver `.ai/templates/` para a forma do artefato consolidado.

## Checkpoint humano — CHK-001

### Identificação

- ID: CHK-001
- Gate: 1 — escopo e contrato
- Entrega: FEATURE-001
- Obrigatório: true

### Decisão pedida

Aprovar o escopo e o contrato da HF-00: introduzir autenticação por JWT stateless + autorização por papéis (ADMINISTRADOR, GESTOR, ASSOCIADO), tornando **breaking** o acesso aos endpoints existentes e assumindo a custódia local de senhas?

### Opções

| Opção | O que implica |
|---|---|
| A — Aprovar como está | segue para design/rollback/risk-review (Gate 2); endpoints existentes passam a exigir auth; testes de integração ajustados na entrega |
| B — Aprovar com mudança de mecanismo | reverter uma premissa (ex.: sessão server-side no lugar de JWT, ou IdP externo); a spec e o contract-check voltam a ser refinados antes de seguir |
| C — Rejeitar | a entrega vai para BLOCKED; HF-01/02/03 permanecem sem base de identidade |

### Material de apoio

- `.ai/deliveries/FEATURE-001/spec.md` — os 9 requisitos e critérios de aceite
- `.ai/deliveries/FEATURE-001/spec-review.md` — a lente adversarial; em especial o achado A-13 (custódia de senha/LGPD) e o risco aceito A-10/A-14 (propagação de papel no próximo token)
- `.ai/deliveries/FEATURE-001/contract-check.md` — a classificação breaking e os consumidores encontrados

### Decisão registrada

- Resultado: approved
- Data: 2026-12-07T12:04:06Z
- Quem decidiu: user (xguerreiro)
- Opção escolhida: A — aprovar como está

### Citação literal

> As palavras de quem aprovou, COPIADAS.

```text
eu aprovo como está
```

### Âncora externa

- Referência: https://github.com/xguerreiro/votacao/pull/2 — PR do planejamento; aprovador deve registrar review "Approve" para âncora verificável por terceiro.

### Limites desta evidência

> Texto fixo. Não editar.

A citação literal reduz a autoatestação, mas **não a elimina**: quem transcreve é o
mesmo agente que pediu a aprovação. O que torna esta aprovação verificável por um
terceiro é a **âncora externa** — ela mora fora do arquivo que o agente escreve.
Sem âncora, esta página é a palavra do avaliado sobre si mesmo.

## Checkpoint humano — CHK-002

### Identificação

- ID: CHK-002
- Gate: 2 — decisão técnica
- Entrega: FEATURE-001
- Obrigatório: true

### Decisão pedida

Aprovar a estratégia técnica da HF-00: Spring Security stateless com JWT assinado + denylist de `jti` para logout/revogação, base local de usuários (bcrypt), schema por migração Flyway com seed do 1º admin, e entrega em 2 PRs (infra+login sem enforcement; depois autorização por papel + breaking concentrado)?

### Opções

| Opção | O que implica |
|---|---|
| A — Aprovar como está | segue para TASKING: fatiamento das TASK-001..004 e implementação; força bruta vira follow-up obrigatório |
| B — Aprovar com mudança técnica | ajustar um ponto (ex.: incluir rate limit no escopo, outra divisão de PRs) antes de TASKING |
| C — Rejeitar | a entrega vai para BLOCKED |

### Material de apoio

- `.ai/deliveries/FEATURE-001/design-doc.md` — abordagem, alternativas descartadas, fluxo de falha, estado/concorrência
- `.ai/deliveries/FEATURE-001/delivery-map.md` — fases, checkpoints, critério de conclusão
- `.ai/deliveries/FEATURE-001/pr-strategy.md` — 2 PRs e ordem de merge (breaking concentrado no PR-002)
- `.ai/deliveries/FEATURE-001/rollback-plan.md` — desligar sem reverter, reverter, dados
- `.ai/deliveries/FEATURE-001/risk-review.md` — veredito "pode seguir com as ações listadas" (rate limit como follow-up)

### Decisão registrada

- Resultado: approved
- Data: 2026-12-07T12:09:59Z
- Quem decidiu: user (xguerreiro)
- Opção escolhida: A — aprovar como está

### Citação literal

```text
aprovar
```

### Âncora externa

- Referência: https://github.com/xguerreiro/votacao/pull/2 — PR do planejamento; aprovador deve registrar review "Approve" para âncora verificável por terceiro.

### Limites desta evidência

> Texto fixo. Não editar.

A citação literal reduz a autoatestação, mas **não a elimina**: quem transcreve é o
mesmo agente que pediu a aprovação. O que torna esta aprovação verificável por um
terceiro é a **âncora externa** — ela mora fora do arquivo que o agente escreve.
Sem âncora, esta página é a palavra do avaliado sobre si mesmo.
