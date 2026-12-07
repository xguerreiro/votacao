# TASK-001 — schema de identidade e seed do primeiro administrador

## Objetivo

Adicionar as dependências e a migração que cria o schema de usuário/papel e semeia o primeiro ADMINISTRADOR.

## Arquivos permitidos

- `pom.xml`
- `src/main/resources/db/migration/V1__usuario_e_papel.sql`
- `src/main/resources/db/migration/V2__seed_admin.sql`
- `src/main/resources/application.properties`
- `src/test/java/br/com/coop/votacao/auth/SeedAdminMigrationTest.java`

## Fora de escopo

- Entidades/repositórios JPA (TASK-002)
- Qualquer lógica de autenticação ou autorização (TASK-003/004/005)

## Critérios de aceite

- a migração cria as tabelas de usuário e papel — observável por: `SeedAdminMigrationTest`
- após a migração existe exatamente um ADMINISTRADOR semeado — observável por: `SeedAdminMigrationTest::seedCriaUnicoAdministrador`
- a chave de assinatura do JWT é lida de variável de ambiente (propriedade adicionada) — observável por: `src/main/resources/application.properties`

## Comando de verificação

```bash
mvn test -Dtest=SeedAdminMigrationTest
```

## Orçamento de diff esperado

- nível da mudança: `5`
- arquivos previstos: `5`

## Dependências

- nenhuma

## Definition of Ready

- [x] objetivo cabe em uma frase
- [x] arquivos permitidos em lista fechada
- [x] critérios de aceite observáveis por comando
- [x] checkpoints obrigatórios aprovados
