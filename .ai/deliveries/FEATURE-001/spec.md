# Spec — HF-00: identidade e autorização (fundação)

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
| REQ-001 | TASK-001 | requisição sem JWT recebe 401 |
| REQ-002 | TASK-001 | principal traz papéis acumuláveis do conjunto |
| REQ-003 | TASK-001 | papel insuficiente recebe 403 e suficiente é permitido |
| REQ-004 | TASK-001 | service obtém principal por componente injetável |
| REQ-005 | TASK-001 | credenciais válidas emitem JWT assinado com papéis |
| REQ-006 | TASK-001 | credencial inválida/adulterada é negada 401/403 sem vazar fator |
| REQ-007 | TASK-001 | JWT de usuário deslogado cai na denylist e recebe 401 |
| REQ-008 | TASK-001 | seed cria o primeiro ADMINISTRADOR, sem criação anônima |
| REQ-101 | TASK-001 | segredo em bcrypt; chave do JWT em variável de ambiente |
