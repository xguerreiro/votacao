# Planejamento — FEATURE-001

> **Consolidado de artefatos do formato anterior à v2.0.0** por `.ai/lint/migrate-artifacts.py`:
> `spec.md`
> `contract-check.md`
> `design-doc.md`
> `delivery-map.md`
> `pr-strategy.md`
> Nenhum conteúdo de seção foi reescrito. O que mudou é o arquivo em que cada
> seção mora. Ver `.ai/templates/` para a forma do artefato consolidado.

## Objetivo

Introduzir autenticação e autorização por papéis para que as entregas HF-01/02/03 operem
sobre um principal autenticado, com identidade rastreável para auditoria. Hoje o repositório
não tem autenticação nem autorização alguma (sem Spring Security no `pom.xml`).

## Requisitos funcionais

- REQ-001: O sistema DEVE exigir autenticação nas APIs protegidas e recusar requisição não autenticada com HTTP 401
- REQ-002: O sistema DEVE associar a cada usuário autenticado um ou mais papéis, acumuláveis, dentre ADMINISTRADOR, GESTOR e ASSOCIADO
- REQ-003: SE um usuário autenticado sem o papel exigido acessar um recurso protegido, ENTÃO o sistema DEVE recusar com HTTP 403
- REQ-004: O sistema DEVE disponibilizar às camadas de serviço a identidade do principal (identificador e papéis) para autorização e auditoria
- REQ-005: QUANDO as credenciais apresentadas forem válidas, o sistema DEVE emitir um JWT assinado que carrega o identificador do usuário e seus papéis
- REQ-006: SE as credenciais forem inválidas, ou o JWT estiver expirado ou adulterado, ENTÃO o sistema DEVE negar o acesso sem revelar qual fator falhou
- REQ-007: QUANDO o usuário solicitar logout, o sistema DEVE revogar o JWT via denylist até sua expiração natural, e requisições com JWT revogado DEVEM receber 401
- REQ-008: O sistema DEVE provisionar o primeiro ADMINISTRADOR por seed de migração, sem endpoint anônimo de criação de usuário
- REQ-101: O sistema DEVE armazenar o segredo de credencial apenas como hash bcrypt, nunca em texto claro, e ler a chave de assinatura do JWT de variável de ambiente

## Critérios de aceite

### REQ-001
- Dado uma requisição a um endpoint protegido sem JWT
- Quando ela chega ao sistema
- Então a resposta é 401 e nenhum recurso é exposto

### REQ-002
- Dado um usuário com os papéis GESTOR e ADMINISTRADOR
- Quando sua identidade é resolvida
- Então ela traz os dois papéis, ambos do conjunto {ADMINISTRADOR, GESTOR, ASSOCIADO}

### REQ-003
- Dado um usuário autenticado com papel ASSOCIADO acessando um recurso restrito a GESTOR, e um GESTOR acessando o mesmo recurso
- Quando as duas requisições chegam
- Então a do ASSOCIADO recebe 403 e a do GESTOR é permitida

### REQ-004
- Dado uma requisição autenticada
- Quando um service consulta o principal corrente
- Então obtém o identificador do usuário e seus papéis por um componente de contexto injetável, sem reparsear o cabeçalho HTTP

### REQ-005
- Dado credenciais válidas enviadas ao endpoint de autenticação
- Quando são verificadas
- Então o sistema devolve um JWT que, decodificado e com assinatura válida, contém o usuário e seus papéis

### REQ-006
- Dado credenciais inválidas, ou um JWT adulterado/expirado
- Quando chegam ao sistema
- Então o acesso é negado com 401 (credencial) ou 403 (papel) e corpo genérico, nunca 500, sem indicar se o fator era usuário, senha ou validade

### REQ-007
- Dado um JWT válido cujo usuário fez logout
- Quando esse JWT é reapresentado antes de expirar
- Então a resposta é 401 porque ele está na denylist

### REQ-008
- Dado um banco recém-migrado sem usuários
- Quando a migração de seed roda
- Então existe exatamente um ADMINISTRADOR e não há endpoint anônimo que crie outro

### REQ-101
- Dado um usuário cadastrado
- Quando seu registro é inspecionado no banco
- Então o segredo aparece apenas como hash bcrypt, e a chave de assinatura do JWT não está fixa no código nem no properties versionado

## Premissas

- Mecanismo decidido no Gate 1: Spring Security com JWT stateless assinado + denylist de revogação, base local de usuários, papéis acumuláveis — se revertido, impacto: muda endpoints, cabeçalhos e o modelo de sessão
- Mudança de papel propaga no próximo token (não imediata); revogação imediata só via logout/denylist — risco aceito; se inaceitável, impacto: exige sessão server-side
- O papel ASSOCIADO liga-se ao CPF do associado (ponte para a base da HF-03), por CPF opcional no usuário — se falsa, impacto: muda a regra de elegibilidade e o vínculo identidade↔associado
- Greenfield, schema via migração explícita (Flyway) — se falsa, impacto: exige migração de dados de produção

## Fora de escopo

- Tela/UI de login
- SSO, login social e MFA
- Autoatendimento de recuperação de senha por e-mail
- Proteção a força bruta / bloqueio por tentativas (vira follow-up)
- As regras de negócio de HF-01/02/03 (esta entrega só provê o substrato de identidade e autorização)

## Rastreabilidade

| REQ | Task | Critério |
|---|---|---|
| REQ-001 | TASK-004 | requisição sem JWT recebe 401 |
| REQ-002 | TASK-002 | principal traz papéis acumuláveis do conjunto |
| REQ-003 | TASK-004 | papel insuficiente recebe 403 e suficiente é permitido |
| REQ-004 | TASK-003 | service obtém principal por componente injetável |
| REQ-005 | TASK-003 | credenciais válidas emitem JWT assinado com papéis |
| REQ-006 | TASK-003 | credencial inválida/adulterada é negada sem vazar fator |
| REQ-007 | TASK-005 | JWT de usuário deslogado cai na denylist e recebe 401 |
| REQ-008 | TASK-001 | seed cria o primeiro ADMINISTRADOR, sem criação anônima |
| REQ-101 | TASK-002 | segredo em bcrypt; chave do JWT em variável de ambiente |

## Superfície afetada

| Tipo | Identificação | Arquivo |
|---|---|---|
| API REST | todos os endpoints `/api/v1/pautas/**` passam a exigir autenticação | `src/main/java/br/com/coop/votacao/controller/PautaController.java` |
| API REST | novos endpoints de autenticação: `POST /api/v1/auth/login`, `/refresh`, `/logout` | (novo) `controller/AuthController.java` |
| schema de banco | novas tabelas: usuário (com hash bcrypt e papéis) e denylist de JWT revogado | (novo) migração Flyway |
| config | `SecurityFilterChain` + chave de assinatura do JWT via variável de ambiente | (novo) `config/SecurityConfig.java` |

## Antes × Depois

| Campo / elemento | Antes | Depois | Natureza |
|---|---|---|---|
| Endpoints `/api/v1/pautas/**` | acessíveis sem credencial | exigem JWT válido (401 sem, 403 sem papel) | semântica alterada |
| Autenticação | inexistente | `POST /api/v1/auth/login` emite JWT | adicionado |
| Persistência de identidade | inexistente | tabela de usuário + papéis + denylist | adicionado |

## Consumers encontrados

Comando de busca executado:

```bash
rg -n '@RestController|@RequestMapping|@PostMapping|@GetMapping|/api/v1|SecurityFilterChain|OncePerRequestFilter' src/main/java src/test/java --type java
```

| Consumer | Onde | Como usa | Impacto |
|---|---|---|---|
| VotacaoIntegrationTest | `src/test/java/br/com/coop/votacao/integration/VotacaoIntegrationTest.java` | chama `/api/v1/pautas/**` via MockMvc sem autenticar | requer ajuste |
| PautaController | `src/main/java/br/com/coop/votacao/controller/PautaController.java:23` | expõe os endpoints que passam a ser protegidos | requer ajuste (anotações de autorização) |
| consumidores externos (HTTP) | — | busca não encontrou cliente externo dos endpoints no repositório | nenhum |

## Compatibilidade

- Classificação: breaking
- Se breaking: endpoints hoje anônimos passam a exigir credencial — qualquer cliente anônimo atual (incluindo os testes de integração) deixa de funcionar sem autenticar.

## Versionamento e convivência

- Estratégia: sem janela de convivência — não há consumidor externo em produção (greenfield, premissa do Gate 1); os testes de integração são ajustados na própria entrega para autenticar.
- Prazo de remoção do antigo: imediato na entrada da auth; não há contrato anônimo a preservar.

## Decisão necessária

- Pergunta para o Gate 1: aprovar introduzir autenticação por JWT + autorização por papéis que torna **breaking** o acesso aos endpoints existentes, assumindo a custódia local de senhas (LGPD, achado A-13 da lente)?
- Checkpoint: CHK-001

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

## Fases

| Fase | Entrega observável | Tasks | Depende de |
|---|---|---|---|
| F1 — Fundação de segurança | schema+seed admin; base de usuário (bcrypt); login emite JWT e o filtro valida token (endpoints ainda permitAll) | TASK-001, TASK-002, TASK-003 | nenhuma |
| F2 — Autorização e revogação | endpoints exigem papel (401/403); logout/denylist; testes ajustados | TASK-004, TASK-005 | F1 |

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
