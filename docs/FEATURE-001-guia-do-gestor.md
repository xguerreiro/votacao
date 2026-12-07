# FEATURE-001 (HF-00 — Identidade e Autorização) — Guia do Gestor

> Este documento explica, para quem **não** opera o framework no dia a dia, **o que são** e
> **por que existem** os arquivos gerados no planejamento desta entrega. Ele não repete o
> conteúdo dos artefatos — aponta o racional de cada um.

## 1. O essencial em um parágrafo

Esta entrega adiciona **autenticação e autorização** ao sistema de votação (hoje a API não
tem login nem papéis). Ela foi conduzida pelo **AI SLDC Framework**, que aplica governança
**proporcional ao risco**: como mexer em segurança é o nível mais alto (**Level 5** de 5), a
entrega passou por um planejamento completo e **duas aprovações humanas registradas antes de
qualquer linha de código**. Todos os arquivos abaixo foram produzidos nessa fase de
planejamento. **Nenhum código foi escrito ainda** — e isso é intencional.

## 2. Por que tantos arquivos?

Porque **cada arquivo responde a uma pergunta diferente** e **reduz um risco diferente**. A
regra do framework é dura: só se gera o artefato que responde uma decisão ou corta um risco —
nada é feito "por burocracia". Em uma correção trivial, quase nenhum desses arquivos
existiria. Numa mudança de **segurança**, todos se justificam.

A lógica é uma esteira com **portões humanos**:

```
spec → revisão da spec → análise de contrato → [GATE 1: aprovar escopo]
     → design → mapa → estratégia de PRs → rollback → revisão de risco → [GATE 2: aprovar técnica]
     → (só então) implementação
```

## 3. O que é cada arquivo

Todos vivem em `.ai/deliveries/FEATURE-001/`.

| Arquivo | O que é | Pergunta que responde | Por que importa ao gestor |
|---|---|---|---|
| `delivery-state.json` | O "prontuário" da entrega (fonte única de verdade) | Em que pé está? Qual o nível, o risco, quais gates foram aprovados? | É o painel de controle: status, risco, decisões e rastreabilidade num lugar só |
| `spec.md` | Os requisitos, em linguagem testável | O que vamos construir? | Define o escopo de forma que dá para checar se foi cumprido |
| `spec-review.md` | Uma **revisão adversarial** da própria spec | Onde o requisito está ambíguo, fraco ou perigoso? | Pega requisito ruim **barato** — antes de virar código. Aqui saíram as decisões de mecanismo |
| `contract-check.md` | Análise do que muda no contrato da API/banco | O que isso **quebra** e para quem? | Diz, com busca executada, que a mudança é **breaking** e quem é afetado |
| `human-checkpoint-CHK-001.md` | Registro do **Gate 1** (escopo e contrato) | "Estamos construindo a coisa certa?" | Aprovação humana registrada, com a **frase literal** de quem aprovou e **link externo** (PR) |
| `design-doc.md` | Como será construído | Qual a abordagem, e o que foi descartado? | Mostra as alternativas consideradas e por que a escolhida — decisão técnica transparente |
| `delivery-map.md` | Fases, verificação e critério de conclusão | Em quantas etapas, e quando está "pronto"? | Define o que precisa ser verdade para fechar — sem subjetividade |
| `pr-strategy.md` | Como o trabalho vira Pull Requests | Como revisar isso em pedaços seguros? | Concentra o risco (o "breaking") num PR só, o que torna a revisão possível |
| `rollback-plan.md` | Plano de volta atrás | E se der errado em produção? | Obrigatório em Level 5: diz como desligar/reverter e o que não volta |
| `risk-review.md` | Revisão de segurança com veredito | Qual a superfície de ataque, e pode seguir? | Avalia autorização, dado sensível e abuso **antes** do código; emite um veredito que pode **bloquear** |
| `human-checkpoint-CHK-002.md` | Registro do **Gate 2** (decisão técnica) | "A estratégia técnica é aceitável?" | Segunda aprovação humana registrada, também com citação literal e âncora |
| `task-card-TASK-00N.md` (×5) | O contrato de escopo de cada tarefa de implementação | O que cada tarefa toca, e como se verifica que ficou pronta? | Quebra a feature em pedaços pequenos e revisáveis, com arquivos permitidos fechados — ainda **sem código** |

## 4. Os dois portões humanos (o coração da governança)

O framework não deixa o agente decidir sozinho o que tem risco de produto. Ele **para** e
pede decisão humana em dois pontos, e **registra** a resposta de forma auditável:

- **Gate 1 — Escopo e contrato:** aprovou-se construir autenticação por token (JWT) e papéis,
  ciente de que isso **quebra** o acesso atual aos endpoints e de que o sistema passa a
  **guardar senhas** (implicação de LGPD).
- **Gate 2 — Decisão técnica:** aprovou-se a estratégia (Spring Security + token assinado +
  lista de revogação, banco local, migração de schema, entrega em 2 PRs).

Cada aprovação guarda três coisas: a **decisão**, a **citação literal** de quem aprovou, e
uma **âncora externa** (o Pull Request) — para que um terceiro possa conferir que a aprovação
realmente aconteceu, e não foi o próprio agente dizendo que foi aprovado.

## 5. O que isso garante na prática

- **Risco tratado cedo, no papel:** os pontos sensíveis (quebra de contrato, custódia de
  senha, revogação de acesso, força bruta) foram levantados **antes** de existir código.
- **Rastreabilidade ponta a ponta:** cada requisito aponta para a verificação que o cobre;
  cada decisão tem autor, data e âncora.
- **Reversibilidade pensada:** existe um plano de rollback antes do deploy, não depois do
  incidente.
- **Nada de surpresa:** a mudança que quebra compatibilidade está isolada e declarada.

## 6. O fatiamento — as 5 tarefas (ainda sem código)

A feature foi quebrada em **cinco tarefas pequenas**, cada uma com um card que declara seus
**arquivos permitidos** (lista fechada), seus critérios de aceite testáveis e seu comando de
verificação. A ordem é imposta por dependências; nenhuma linha de código foi escrita.

| Tarefa | O que faz | Depende de |
|---|---|---|
| TASK-001 | schema de identidade + seed do 1º administrador | — |
| TASK-002 | modelo e repositório de usuário (senha em bcrypt, papéis) | TASK-001 |
| TASK-003 | autenticação: emite e valida JWT + login (endpoints ainda abertos) | TASK-002 |
| TASK-004 | **ativa o corte de acesso**: autorização por papel + ajuste dos testes | TASK-003 |
| TASK-005 | logout + revogação de token (denylist) | TASK-004 |

As tarefas 001–003 formam o **PR-001** (infra+login, não quebra nada); as 004–005 formam o
**PR-002**, onde o *breaking* fica concentrado e revisável junto com os testes.

## 7. Onde estamos e o que vem a seguir

- **Status atual:** planejamento **concluído e aprovado** (Gates 1 e 2) e **fatiado**. A
  entrega está em `READY_FOR_IMPLEMENTATION`, com a TASK-001 pronta para começar.
- **Linha-base dos testes capturada:** `mvn test` com 22 testes, todos passando — é o ponto
  de referência para detectar qualquer regressão durante a implementação.
- **Próximo passo:** implementar, **uma tarefa por vez**, cada uma restrita aos seus arquivos
  permitidos e verificada contra a linha-base. A implementação é uma decisão explícita
  — o agente não começa a codar sozinho.
- **Follow-up registrado:** proteção contra força bruta no login (rate limit) foi aceita como
  pendência obrigatória **antes de ir a produção**.

## 8. Nota sobre as outras três histórias

Esta é a **primeira** de quatro entregas. As outras três — cadastro de assembleias/associados
(HF-03), encerramento e publicação (HF-01) e painel do gestor (HF-02) — já estão
**classificadas** e dependem desta base de identidade. Elas serão planejadas pelo mesmo
processo, uma a uma, com os mesmos portões humanos.

---

*Gerado no fluxo do AI SLDC Framework. Os artefatos citados estão em
`.ai/deliveries/FEATURE-001/` e no Pull Request de planejamento.*
