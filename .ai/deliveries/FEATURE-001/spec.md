# Spec — HF-00: identidade e autorização (fundação)

## Objetivo

Introduzir autenticação e autorização por papéis para que as entregas HF-01/02/03 operem
sobre um principal autenticado, com identidade rastreável para auditoria. Hoje o repositório
não tem autenticação nem autorização alguma (sem Spring Security no `pom.xml`).

## Requisitos funcionais

- REQ-001: O sistema DEVE exigir autenticação nas APIs protegidas e recusar requisição não autenticada com HTTP 401
- REQ-002: O sistema DEVE associar a cada usuário autenticado um ou mais papéis dentre ADMINISTRADOR, GESTOR e ASSOCIADO
- REQ-003: SE um usuário autenticado sem o papel exigido acessar um recurso protegido, ENTÃO o sistema DEVE recusar com HTTP 403
- REQ-004: O sistema DEVE disponibilizar às camadas de serviço a identidade do principal (identificador e papéis) para autorização e auditoria
- REQ-005: QUANDO as credenciais apresentadas forem válidas, o sistema DEVE emitir uma credencial de acesso que carrega o identificador do usuário e seus papéis
- REQ-006: SE as credenciais forem inválidas, ou a credencial de acesso estiver expirada ou adulterada, ENTÃO o sistema DEVE negar o acesso sem revelar qual fator falhou
- REQ-101: O sistema DEVE armazenar o segredo de credencial apenas como hash forte, nunca em texto claro, e ler chaves/segredos de variáveis de ambiente

## Critérios de aceite

### REQ-001
- Dado uma requisição a um endpoint protegido sem credencial de acesso
- Quando ela chega ao sistema
- Então a resposta é 401 e nenhum recurso é exposto

### REQ-002
- Dado um usuário autenticado
- Quando sua identidade é resolvida
- Então ela traz ao menos um papel do conjunto {ADMINISTRADOR, GESTOR, ASSOCIADO}

### REQ-003
- Dado um usuário autenticado com papel ASSOCIADO
- Quando ele acessa um recurso restrito a GESTOR
- Então a resposta é 403 e a ação não ocorre

### REQ-004
- Dado uma requisição autenticada
- Quando um service consulta o principal corrente
- Então obtém o identificador do usuário e seus papéis sem reparsear o cabeçalho HTTP

### REQ-005
- Dado credenciais válidas enviadas ao endpoint de autenticação
- Quando são verificadas
- Então o sistema devolve uma credencial de acesso que, decodificada, contém o usuário e seus papéis

### REQ-006
- Dado credenciais inválidas ou uma credencial de acesso adulterada/expirada
- Quando chegam ao sistema
- Então o acesso é negado com mensagem genérica, sem indicar se o fator era usuário, senha ou validade

### REQ-101
- Dado um usuário cadastrado
- Quando seu registro é inspecionado no banco
- Então o segredo aparece apenas como hash, e nenhuma chave/segredo está fixa no código ou no properties versionado

## Premissas

- Mecanismo = Spring Security com autenticação stateless por JWT assinado, papéis no token — se falsa, impacto: mudam os endpoints de login/refresh, os cabeçalhos e o modelo de sessão (Gate 1)
- Base de usuários/credenciais é local (tabela de usuários com papéis), não IdP externo — se falsa, impacto: integra-se um provedor externo e o escopo/contrato muda (Gate 1)
- O papel ASSOCIADO vincula-se ao CPF do associado, fazendo a ponte para a base da HF-03 — se falsa, impacto: muda a regra de elegibilidade e o vínculo identidade↔associado
- Greenfield, schema via migração explícita (Flyway) — se falsa, impacto: exige migração de dados de produção

## Fora de escopo

- Tela/UI de login
- SSO, login social e MFA
- Autoatendimento de recuperação de senha por e-mail
- As regras de negócio de HF-01/02/03 (esta entrega só provê o substrato de identidade e autorização)

## Rastreabilidade

| REQ | Task | Critério |
|---|---|---|
| REQ-001 | TASK-001 | requisição sem credencial recebe 401 |
| REQ-002 | TASK-001 | principal autenticado tem papel do conjunto |
| REQ-003 | TASK-001 | papel insuficiente recebe 403 |
| REQ-004 | TASK-001 | service obtém identificador e papéis do principal |
| REQ-005 | TASK-001 | credenciais válidas emitem credencial de acesso com papéis |
| REQ-006 | TASK-001 | credencial inválida/adulterada é negada sem vazar o fator |
| REQ-101 | TASK-001 | segredo só como hash; chaves em variável de ambiente |
