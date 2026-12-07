# TASK-004 — autorização por papel nos endpoints (ativa o breaking)

## Objetivo

Exigir autenticação e papel nos endpoints de pauta e ajustar os testes de integração para autenticar.

## Arquivos permitidos

- `src/main/java/br/com/coop/votacao/config/SecurityConfig.java`
- `src/main/java/br/com/coop/votacao/controller/PautaController.java`
- `src/test/java/br/com/coop/votacao/integration/VotacaoIntegrationTest.java`

## Fora de escopo

- Logout e denylist (TASK-005)
- Mudança nas regras de negócio de pauta/sessão/voto (pertencem às HFs futuras)

## Critérios de aceite

- requisição sem JWT a endpoint protegido recebe 401 — observável por: `VotacaoIntegrationTest::semTokenRecebe401`
- usuário com papel insuficiente recebe 403 e com papel suficiente é permitido — observável por: `VotacaoIntegrationTest::papelInsuficiente403 eSuficientePermitido`
- os testes de integração existentes passam autenticando — observável por: `mvn test -Dtest=VotacaoIntegrationTest`

## Comando de verificação

```bash
mvn test -Dtest=VotacaoIntegrationTest
```

## Orçamento de diff esperado

- nível da mudança: `5`
- arquivos previstos: `3`

## Dependências

- `TASK-003` — usa o filtro e a configuração de segurança

## Definition of Ready

- [x] objetivo cabe em uma frase
- [x] arquivos permitidos em lista fechada
- [x] critérios de aceite observáveis por comando
- [x] checkpoints obrigatórios aprovados
