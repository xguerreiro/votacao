# Checkpoint humano — CHK-001

## Identificação

- ID: CHK-001
- Gate: 1 — escopo e contrato
- Entrega: FEATURE-001
- Obrigatório: true

## Decisão pedida

Aprovar o escopo e o contrato da HF-00: introduzir autenticação por JWT stateless + autorização por papéis (ADMINISTRADOR, GESTOR, ASSOCIADO), tornando **breaking** o acesso aos endpoints existentes e assumindo a custódia local de senhas?

## Opções

| Opção | O que implica |
|---|---|
| A — Aprovar como está | segue para design/rollback/risk-review (Gate 2); endpoints existentes passam a exigir auth; testes de integração ajustados na entrega |
| B — Aprovar com mudança de mecanismo | reverter uma premissa (ex.: sessão server-side no lugar de JWT, ou IdP externo); a spec e o contract-check voltam a ser refinados antes de seguir |
| C — Rejeitar | a entrega vai para BLOCKED; HF-01/02/03 permanecem sem base de identidade |

## Material de apoio

- `.ai/deliveries/FEATURE-001/spec.md` — os 9 requisitos e critérios de aceite
- `.ai/deliveries/FEATURE-001/spec-review.md` — a lente adversarial; em especial o achado A-13 (custódia de senha/LGPD) e o risco aceito A-10/A-14 (propagação de papel no próximo token)
- `.ai/deliveries/FEATURE-001/contract-check.md` — a classificação breaking e os consumidores encontrados

## Decisão registrada

- Resultado: approved
- Data: 2026-12-07T12:04:06Z
- Quem decidiu: user (xguerreiro)
- Opção escolhida: A — aprovar como está

## Citação literal

> As palavras de quem aprovou, COPIADAS.

```text
eu aprovo como está
```

## Âncora externa

- Referência: https://github.com/xguerreiro/votacao/pull/2 — PR do planejamento; aprovador deve registrar review "Approve" para âncora verificável por terceiro.

## Limites desta evidência

> Texto fixo. Não editar.

A citação literal reduz a autoatestação, mas **não a elimina**: quem transcreve é o
mesmo agente que pediu a aprovação. O que torna esta aprovação verificável por um
terceiro é a **âncora externa** — ela mora fora do arquivo que o agente escreve.
Sem âncora, esta página é a palavra do avaliado sobre si mesmo.
