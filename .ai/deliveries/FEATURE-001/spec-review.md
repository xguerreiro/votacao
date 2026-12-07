# Lente adversarial de spec — FEATURE-001 (HF-00)

> Insumo do Gate 1, nunca veredito. A lente roda de novo a cada revisão da spec até o Gate 1 aprovar.
> Seis vias percorridas sobre `spec.md`. Cada achado traz a seção atacada e o que mudaria se aceito.

## Achados

### Via: requisito ambíguo
- **A-01 — REQ-005 (credencial de acesso).** "Credencial de acesso" não decide entre JWT stateless e sessão/opaco server-side. Dois devs implementam diferente. *Mudaria:* contrato (endpoints de login/refresh, cabeçalhos) e o modelo de sessão — é decisão de Gate 1.
- **A-02 — REQ-002 (um ou mais papéis).** Não diz se papéis são exclusivos ou acumuláveis (um GESTOR pode ser ADMINISTRADOR?). *Mudaria:* o modelo de autorização e a forma do dado de papéis.

### Via: requisito não testável
- **A-03 — REQ-004 ("sem reparsear o cabeçalho").** Critério não é observável objetivamente. *Mudaria:* o critério precisa virar algo verificável (ex.: existe um `Principal`/componente de contexto injetável).
- **A-04 — REQ-101 ("hash forte").** "Forte" não nomeia algoritmo nem custo (bcrypt? argon2?). *Mudaria:* um hash fraco passaria no critério atual; precisa fixar o padrão.

### Via: requisito ausente
- **A-05 — Expiração/renovação/revogação de credencial.** Não há logout, refresh nem revogação. *Mudaria:* acrescenta endpoints e estado → contrato e escopo.
- **A-06 — Bootstrap do primeiro ADMINISTRADOR.** Ninguém pode criar o primeiro admin. *Mudaria:* exige requisito de seed/bootstrap.
- **A-07 — Proteção a força bruta no login.** Sem bloqueio/limite de tentativas. *Mudaria:* requisito de segunda ordem na área de REQ-101.

### Via: critério que passa com implementação errada
- **A-08 — REQ-003 (403).** Uma implementação que responde 403 para tudo (até o permitido) passa no único critério. *Mudaria:* o critério precisa do caso positivo (papel suficiente é permitido).
- **A-09 — REQ-006 (mensagem genérica).** Uma implementação que responde 500 para tudo "não revela o fator" e passa. *Mudaria:* o critério precisa fixar 401/403 com corpo genérico, não erro genérico.

### Via: premissa que, se falsa, muda a entrega
- **A-10 — JWT stateless (premissa 1).** Se a cooperativa precisa revogar acesso na hora (um gestor destituído no meio da assembleia), JWT stateless só expira no tempo do token. *Mudaria:* força sessão/opaco ou denylist — arquitetura diferente. Colide com a integridade de autoria da HF-01.
- **A-11 — Base local de usuários (premissa 2).** Se já existe IdP/AD corporativo, construir auth local duplica identidade. *Mudaria:* todo o mecanismo.
- **A-12 — Vínculo ASSOCIADO↔CPF (premissa 3).** Se um associado tem múltiplos logins ou nenhum, a ponte para a elegibilidade da HF-03 quebra. *Mudaria:* a regra de elegibilidade e o acoplamento entre as entregas.

### Via: consequência de segunda ordem
- **A-13 — Virar custodiante de senha.** Uma base local de credenciais torna o sistema guardião de senhas: nova superfície de vazamento (PII + credenciais) e obrigação de LGPD que ninguém pediu.
- **A-14 — Papéis embutidos no token.** Mudança de papel só vale após renovar o token: um gestor rebaixado mantém poderes até o token expirar — mina diretamente a auditoria de "quem encerrou/publicou" da HF-01.

## O que NÃO foi atacado (limites declarados)
- Viabilidade de implementação (escolha de biblioteca JWT, configuração do Spring Security) — é pergunta do design, não da spec.
- Se existe um IdP corporativo de fato — informação que não está no repositório nem na spec; depende do contexto da cooperativa (vira pergunta de Gate 1, A-11).

## 2ª passada — após refino do Gate 1 (defaults aprovados na conversa)

Decisões de mecanismo registradas; spec revisada. Situação de cada achado:

- **Resolvidos pela decisão:** A-01 (JWT stateless definido, REQ-005), A-02 (papéis acumuláveis, REQ-002), A-11 (base local), A-12 (ponte CPF opcional).
- **Reparados na spec:** A-03 (REQ-004 agora cita componente de contexto injetável), A-04 (REQ-101 fixa bcrypt), A-05 (REQ-007 logout/denylist), A-06 (REQ-008 seed do 1º admin), A-08 (REQ-003 ganhou caso positivo), A-09 (REQ-006 fixa 401/403, nunca 500).
- **Risco aceito e declarado:** A-10/A-14 — propagação de papel no próximo token; revogação imediata só via logout/denylist. Premissa registrada na spec.
- **Movido para follow-up (fora de escopo):** A-07 (força bruta).
- **Consequência de 2ª ordem remanescente, insumo do Gate 1:** A-13 — o sistema passa a custodiar senhas (LGPD). Não some com a decisão; fica explícito para quem aprova o Gate 1.

Nenhum achado novo surgiu na 2ª passada sobre a spec revisada.
