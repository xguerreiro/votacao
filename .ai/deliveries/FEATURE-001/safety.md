# Segurança e reversibilidade — FEATURE-001

> **Consolidado de artefatos do formato anterior à v2.0.0** por `.ai/lint/migrate-artifacts.py`:
> `risk-review.md`
> `rollback-plan.md`
> Nenhum conteúdo de seção foi reescrito. O que mudou é o arquivo em que cada
> seção mora. Ver `.ai/templates/` para a forma do artefato consolidado.

## Superfície de ataque

| Entrada | Origem | Confiável | Validação |
|---|---|---|---|
| credenciais do login (usuário/senha) | externa | não | verificação bcrypt; (rate limit em follow-up) |
| `Authorization: Bearer <JWT>` | externa | não | assinatura + expiração + checagem de denylist |
| payloads dos endpoints `/api/v1/pautas/**` | externa | não | Bean Validation existente + autorização por papel |

## Autorização

- Quem pode executar: ADMINISTRADOR, GESTOR, ASSOCIADO conforme o endpoint (papéis das HFs futuras)
- Onde a decisão é tomada: `src/main/java/br/com/coop/votacao/config/SecurityConfig.java` + anotações no controller
- É possível executar sem passar por ela: não — o `JwtAuthFilter` roda antes do controller na cadeia do Spring Security

## Dado sensível

| Dado | Onde trafega | Onde repousa | Em log | Mascarado |
|---|---|---|---|---|
| senha | corpo do login (sobre TLS) | tabela `usuario` como hash bcrypt | não | sim (nunca logada) |
| JWT | header Authorization | não repousa (stateless); `jti` na denylist | não | sim |
| CPF (vínculo do associado) | claim/campo de usuário | tabela `usuario` | não | parcial |

## Falha e abuso

- O que acontece se chamarem duas vezes: login emite dois tokens válidos (sem efeito colateral); logout do mesmo `jti` é idempotente
- O que acontece se pararem no meio: sem estado preso — o token é stateless e a denylist é append-only
- O que um ator malicioso tentaria primeiro: força bruta no login · mitigação: rate limit (follow-up antes de produção); e roubo de token · mitigação: expiração curta + denylist + TLS

## Reversibilidade

- A mudança é reversível: parcialmente
- O que não volta atrás: as tabelas e os usuários criados ficam no banco (inertes após o rollback); nenhum efeito externo
- Referência ao plano de rollback: `.ai/deliveries/FEATURE-001/rollback-plan.md`

## Achados

| Severidade | Achado | Ação exigida antes de implementar |
|---|---|---|
| aceito | papel rebaixado vale até o token expirar (A-14) | nenhuma — mitigado por expiração curta + denylist |
| aceito | custódia local de senha / LGPD (A-13) | nenhuma — bcrypt, sem log, escopo mínimo |
| relevante | login sem proteção a força bruta (A-07) | registrar follow-up obrigatório de rate limit antes de ir a produção |
| aceito | chave de assinatura do JWT | nenhuma — lida de variável de ambiente, nunca versionada |

## Veredito

pode seguir com as ações listadas

## O que pode dar errado

| Cenário | Como se percebe | Gravidade |
|---|---|---|
| Enforcement bloqueia usuários legítimos (401/403 indevido) | pico de 401/403 e usuários sem acesso após o PR-002 | alta |
| Chave de assinatura ausente/incorreta derruba o login | login retorna 500/401 em massa | alta |
| Migração Flyway falha na subida | aplicação não sobe; erro de migração no log | média |

## Desligar sem reverter

- Mecanismo: reverter o PR-002 (o breaking está concentrado nele); o PR-001 deixa a auth presente porém com endpoints em permitAll.
- Comando: `git revert <merge do PR-002>` e redeploy, ou redeploy do release imediatamente anterior ao PR-002.
- Tempo até o efeito parar: um ciclo de deploy (o acesso volta a ser anônimo assim que o artefato anterior sobe).

## Reverter

- Passos: 1) redeploy do artefato anterior ao PR-002; 2) confirmar endpoints respondendo sem exigir token; 3) manter a chave do JWT configurada (inerte sem o enforcement).
- O que NÃO é revertido pelo deploy anterior: as tabelas `usuario`/denylist e os usuários já criados — ficam no banco, inertes.
- Compensação para o que não volta: não aplicável (dados inertes, sem efeito externo).

## Dados

- Migração é reversível: sim (as tabelas são aditivas; o app anterior ignora-as).
- Script de reversão: não existe — a reversão do app não exige derrubar as tabelas; drop manual é opcional e fora do caminho de rollback.
- Perda de dado possível: nenhuma (tabelas novas e isoladas do domínio existente).

## Validação do rollback

- Como foi exercitado: ainda NÃO exercitado — planejado para ambiente de teste (H2/perfil test e um Postgres descartável) antes do merge do PR-002.
- Quando: pendente (antes do merge do PR-002)
- Resultado: pendente
- Quem executou: pendente (a definir na implementação)
