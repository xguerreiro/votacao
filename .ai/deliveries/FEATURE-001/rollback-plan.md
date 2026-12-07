# Plano de rollback — HF-00: identidade e autorização

## O que pode dar errado

| Cenário | Como se percebe | Gravidade |
|---|---|---|
| Enforcement bloqueia usuários legítimos (401/403 indevido) | pico de 401/403 e usuários sem acesso após o PR-002 | alta |
| Chave de assinatura ausente/incorreta derruba o login | login retorna 500/401 em massa | alta |
| Migração Flyway falha na subida | aplicação não sobe; erro de migração no log | média |

## Desligar sem reverter

- Mecanismo: reverter o PR-002 (o breaking está concentrado nele); o PR-001 deixa a auth presente porém com endpoints em permitAll.
- Comando: `git revert <merge do PR-002>` e redeploy, ou redeploy do release imediatamente anterior ao PR-002.
- Tempo até o efeito parar: um ciclo de deploy (o acesso volta a ser anônimo assim que o artefato anterior sobe).

## Reverter

- Passos: 1) redeploy do artefato anterior ao PR-002; 2) confirmar endpoints respondendo sem exigir token; 3) manter a chave do JWT configurada (inerte sem o enforcement).
- O que NÃO é revertido pelo deploy anterior: as tabelas `usuario`/denylist e os usuários já criados — ficam no banco, inertes.
- Compensação para o que não volta: não aplicável (dados inertes, sem efeito externo).

## Dados

- Migração é reversível: sim (as tabelas são aditivas; o app anterior ignora-as).
- Script de reversão: não existe — a reversão do app não exige derrubar as tabelas; drop manual é opcional e fora do caminho de rollback.
- Perda de dado possível: nenhuma (tabelas novas e isoladas do domínio existente).

## Validação do rollback

- Como foi exercitado: ainda NÃO exercitado — planejado para ambiente de teste (H2/perfil test e um Postgres descartável) antes do merge do PR-002.
- Quando: pendente (antes do merge do PR-002)
- Resultado: pendente
- Quem executou: pendente (a definir na implementação)
