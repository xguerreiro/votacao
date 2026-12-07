# Checkpoint humano — CHK-002

## Identificação

- ID: CHK-002
- Gate: 2 — decisão técnica
- Entrega: FEATURE-001
- Obrigatório: true

## Decisão pedida

Aprovar a estratégia técnica da HF-00: Spring Security stateless com JWT assinado + denylist de `jti` para logout/revogação, base local de usuários (bcrypt), schema por migração Flyway com seed do 1º admin, e entrega em 2 PRs (infra+login sem enforcement; depois autorização por papel + breaking concentrado)?

## Opções

| Opção | O que implica |
|---|---|
| A — Aprovar como está | segue para TASKING: fatiamento das TASK-001..004 e implementação; força bruta vira follow-up obrigatório |
| B — Aprovar com mudança técnica | ajustar um ponto (ex.: incluir rate limit no escopo, outra divisão de PRs) antes de TASKING |
| C — Rejeitar | a entrega vai para BLOCKED |

## Material de apoio

- `.ai/deliveries/FEATURE-001/design-doc.md` — abordagem, alternativas descartadas, fluxo de falha, estado/concorrência
- `.ai/deliveries/FEATURE-001/delivery-map.md` — fases, checkpoints, critério de conclusão
- `.ai/deliveries/FEATURE-001/pr-strategy.md` — 2 PRs e ordem de merge (breaking concentrado no PR-002)
- `.ai/deliveries/FEATURE-001/rollback-plan.md` — desligar sem reverter, reverter, dados
- `.ai/deliveries/FEATURE-001/risk-review.md` — veredito "pode seguir com as ações listadas" (rate limit como follow-up)

## Decisão registrada

- Resultado: approved
- Data: 2026-12-07T12:09:59Z
- Quem decidiu: user (xguerreiro)
- Opção escolhida: A — aprovar como está

## Citação literal

```text
aprovar
```

## Âncora externa

- Referência: https://github.com/xguerreiro/votacao/pull/2 — PR do planejamento; aprovador deve registrar review "Approve" para âncora verificável por terceiro.

## Limites desta evidência

> Texto fixo. Não editar.

A citação literal reduz a autoatestação, mas **não a elimina**: quem transcreve é o
mesmo agente que pediu a aprovação. O que torna esta aprovação verificável por um
terceiro é a **âncora externa** — ela mora fora do arquivo que o agente escreve.
Sem âncora, esta página é a palavra do avaliado sobre si mesmo.
