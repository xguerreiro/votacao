# Revisão de risco — HF-00: identidade e autorização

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
