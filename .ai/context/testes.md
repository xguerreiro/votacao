# Contexto do repositório — `testes`

> Um arquivo por tema. Teto de 80 linhas. Arquivos `*.summary.md` são PROIBIDOS:
> o resumo vive na seção `## Resumo` deste arquivo.

## Resumo

Como os testes são escritos: unitário com Mockito por service e integração ponta a ponta com
MockMvc + H2. Carregue inteiro antes de escrever ou alterar teste.

## Padrão: teste unitário de service com Mockito

- status: established
- evidência: `src/test/java/br/com/coop/votacao/service/VotoServiceTest.java`
- descrição: service testado com `@ExtendWith(MockitoExtension.class)`, dependências `@Mock`, instância criada no `@BeforeEach`; asserções com AssertJ (`assertThat`, `assertThatThrownBy`) e verificação de interação com `verify`/`never`.
- quando usar: cobrir regra de negócio de um service isoladamente, sem subir contexto Spring.

## Padrão: teste de integração com MockMvc e perfil `test`

- status: established
- evidência: `src/test/java/br/com/coop/votacao/integration/VotacaoIntegrationTest.java`
- descrição: fluxo ponta a ponta com `@SpringBootTest` + `@AutoConfigureMockMvc` + `@ActiveProfiles("test")`, exercitando os endpoints via `MockMvc` contra H2 em memória; asserções sobre status e `jsonPath`.
- quando usar: validar o contrato HTTP e a integração entre camadas de um fluxo completo.

## Padrão: cenários de regra de negócio como teste

- status: established
- evidência: `src/test/java/br/com/coop/votacao/integration/VotacaoIntegrationTest.java`
- descrição: regras como voto duplicado, sessão fechada, sessão duplicada e pauta sem sessão têm teste dedicado que afirma a `RegraNegocioException`/status esperado.
- quando usar: ao adicionar ou mudar uma regra de negócio, cobrir o caminho de erro, não só o feliz.
