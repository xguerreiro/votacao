# Contexto do repositório — `persistencia`

> Um arquivo por tema. Teto de 80 linhas. Arquivos `*.summary.md` são PROIBIDOS:
> o resumo vive na seção `## Resumo` deste arquivo.

## Resumo

Como entidades, repositórios e consultas são escritos, e a diferença de banco entre produção
(Postgres) e teste (H2). Carregue inteiro antes de mexer em entidade, repositório ou query.

## Padrão: entidade JPA com construtor de domínio

- status: established
- evidência: `src/main/java/br/com/coop/votacao/entity/Voto.java`
- descrição: entidade tem `@Id` com `GenerationType.IDENTITY`, construtor sem-arg protegido pelo JPA e um construtor de domínio que inicializa os campos obrigatórios; só getters, sem setters.
- quando usar: ao criar ou alterar entidade persistida.

## Padrão: repositório Spring Data com derived query

- status: established
- evidência: `src/main/java/br/com/coop/votacao/repository/VotoRepository.java`
- descrição: repositórios estendem `JpaRepository` e usam derived queries (`existsByPautaIdAndAssociadoId`, `findByPautaId`) para leitura simples.
- quando usar: consultas que o nome do método já descreve sem ambiguidade.

## Padrão: projeção via `@Query` JPQL com interface

- status: established
- evidência: `src/main/java/br/com/coop/votacao/model/OpcaoContagemModel.java`
- descrição: agregação (contagem de votos por opção) é feita com `@Query` JPQL projetando numa interface/record de contagem, em vez de carregar entidades para somar em memória.
- quando usar: agregações e contagens — empurrar o cálculo para o banco.

## Padrão: Postgres em produção, H2 em teste

- status: established
- evidência: `src/test/resources/application-test.properties`
- descrição: produção usa Postgres (`ddl-auto=update`) com credenciais por variável de ambiente; teste usa H2 em memória com `MODE=PostgreSQL` e `ddl-auto=create-drop` no perfil `test`.
- quando usar: ao configurar acesso a dados ou escrever teste que toca o banco.
