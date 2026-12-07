# TASK-003 — autenticação: emissão e validação de JWT + login

## Objetivo

Expor o login que emite JWT assinado e o filtro que valida o token e popula o principal (endpoints ainda em permitAll).

## Arquivos permitidos

- `src/main/java/br/com/coop/votacao/security/JwtService.java`
- `src/main/java/br/com/coop/votacao/security/JwtAuthFilter.java`
- `src/main/java/br/com/coop/votacao/config/SecurityConfig.java`
- `src/main/java/br/com/coop/votacao/controller/AuthController.java`
- `src/test/java/br/com/coop/votacao/auth/AuthLoginTest.java`

## Fora de escopo

- Restrição de acesso por papel nos endpoints de pauta (TASK-004)
- Logout e denylist de revogação (TASK-005)

## Critérios de aceite

- credenciais válidas retornam um JWT assinado contendo id e papéis — observável por: `AuthLoginTest::loginValidoEmiteJwtComPapeis`
- um JWT adulterado ou expirado é recusado pelo filtro — observável por: `AuthLoginTest::tokenAdulteradoEhRecusado`
- o principal (id + papéis) fica disponível às camadas via SecurityContext — observável por: `AuthLoginTest::principalDisponivelNoContexto`

## Comando de verificação

```bash
mvn test -Dtest=AuthLoginTest
```

## Orçamento de diff esperado

- nível da mudança: `5`
- arquivos previstos: `5`

## Dependências

- `TASK-002` — usa a entidade e o repositório de usuário

## Definition of Ready

- [x] objetivo cabe em uma frase
- [x] arquivos permitidos em lista fechada
- [x] critérios de aceite observáveis por comando
- [x] checkpoints obrigatórios aprovados
