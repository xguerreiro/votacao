# Contexto do repositório — `arquitetura`

> Um arquivo por tema. Teto de 80 linhas. Arquivos `*.summary.md` são PROIBIDOS:
> o resumo vive na seção `## Resumo` deste arquivo.

## Resumo

Como o código é organizado em camadas e como os objetos fluem entre elas. Carregue inteiro
antes de criar endpoint, service ou DTO novo, para seguir a separação controller/service/repository.

## Padrão: camadas controller → service → repository

- status: established
- evidência: `src/main/java/br/com/coop/votacao/controller/PautaController.java`
- descrição: o controller só valida entrada, chama o service e monta a resposta; a regra de negócio e o `@Transactional` ficam no service; o acesso a dados fica no repository.
- quando usar: toda funcionalidade nova — nunca colocar regra de negócio no controller nem acesso a repositório fora do service.

## Padrão: injeção por construtor

- status: established
- evidência: `src/main/java/br/com/coop/votacao/service/VotoService.java:28`
- descrição: dependências são `final` e recebidas por construtor; não há `@Autowired` em campo.
- quando usar: toda classe gerenciada pelo Spring (`@Service`, `@Component`, `@RestController`).

## Padrão: DTO record com factory `from`

- status: established
- evidência: `src/main/java/br/com/coop/votacao/controller/response/PautaResponse.java`
- descrição: a resposta da API é um `record` imutável com método estático `from(entidade)` que a converte; a entidade JPA nunca é serializada direto.
- quando usar: ao expor dados de uma entidade num endpoint.

## Padrão: model record para cálculo de domínio

- status: established
- evidência: `src/main/java/br/com/coop/votacao/model/ApuracaoVotosModel.java`
- descrição: cálculo puro (apuração do resultado) mora num `record` com método de fábrica `de(...)` e lógica em métodos próprios, separado de entidade e de DTO de API.
- quando usar: quando há cálculo/derivação de domínio que não é nem persistência nem contrato HTTP.
