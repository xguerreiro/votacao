# TASK-002 — modelo e repositório de usuário com papéis

## Objetivo

Criar a entidade de usuário (com senha em bcrypt e papéis acumuláveis) e seu repositório.

## Arquivos permitidos

- `src/main/java/br/com/coop/votacao/entity/Usuario.java`
- `src/main/java/br/com/coop/votacao/enums/PapelEnum.java`
- `src/main/java/br/com/coop/votacao/repository/UsuarioRepository.java`
- `src/test/java/br/com/coop/votacao/repository/UsuarioRepositoryTest.java`

## Fora de escopo

- Emissão/validação de token e endpoints de login (TASK-003)
- Autorização nos endpoints existentes (TASK-004)

## Critérios de aceite

- o usuário persiste um ou mais papéis do conjunto {ADMINISTRADOR, GESTOR, ASSOCIADO} — observável por: `UsuarioRepositoryTest::persistePapeisAcumulaveis`
- a senha é armazenada como hash bcrypt, nunca em texto claro — observável por: `UsuarioRepositoryTest::senhaArmazenadaComoHashBcrypt`

## Comando de verificação

```bash
mvn test -Dtest=UsuarioRepositoryTest
```

## Orçamento de diff esperado

- nível da mudança: `5`
- arquivos previstos: `4`

## Dependências

- `TASK-001` — usa o schema criado pela migração

## Definition of Ready

- [x] objetivo cabe em uma frase
- [x] arquivos permitidos em lista fechada
- [x] critérios de aceite observáveis por comando
- [x] checkpoints obrigatórios aprovados
