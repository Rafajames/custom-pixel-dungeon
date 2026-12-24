# PROMPT DE CONTINUIDADE PARA A PRÓXIMA CONVERSA

Copie tudo abaixo da linha.

---

CONVERSA 03: ROBÔ E AUTOMAÇÕES (etapa A4)

Projeto: Custom Pixel Dungeon, repositório `Rafajames/custom-pixel-dungeon`. Faça **somente a A4**.

**Estado atual**

- A1, A2 e A3 estão prontas e com ok do James para o `main`. Comece do `main`; se o commit "A3: ..." ainda não estiver nele, comece de `claude/project-thread-7lb3ux`.

**Leia antes, nesta ordem**

1. `docs/IMPLEMENTACAO_AUDITORIA_2.md`, principalmente as seções 12 e 13.
2. `docs/transferencias/ETAPA_A2_A3.md`.
3. A auditoria, https://claude.ai/artifact/S9g5eipJdoepPN54NNa1YL: seções 4.3, 4.4 e a etapa A4 da 17.
4. `docs/notas/publicacao-ci.md` e `/mnt/project-files/auditoria2/LEIA-PRIMEIRO.md`.
5. Código: `james/testes/Explorador.java`, `.github/workflows/jogador.yml`, `tools/jogador_resumo.py`.

**Problema**

- O robô mexe na mochila, compra, equipa e calcula caminho com o turno ainda andando. Isso causa quedas que não são do jogo.
- Partida travada ou sem memória pode sair no relatório como normal.
- Download recusado (erro 429) parece defeito do jogo.

**O que fazer**

- O robô só decide com o turno parado. `hero.ready` sozinho não basta. Avalie `Actor.holdTurns(ms)` e `Actor.releaseTurns()`, da A1. Nunca chame `holdTurns` segurando a trava da `GameScene`.
- O relatório separa: queda do personagem, jogo travado, memória cheia, erro do robô, download recusado, falha ao abrir e partida concluída.
- Travado, sem memória ou rodada incompleta ficam vermelhos.

**Saiba antes de começar**

- A rodada agendada da madrugada saiu do `jogador.yml` a pedido do James (`b99f02358`). Não religue. O disparo manual continua. A lista de personagens mudou em `290c0e7e0`.
- `claude/project-thread-8bbwr3` tem uma espera maior pelo Maven no `jogador.yml`, nunca publicada: veja se ainda faz falta. A cópia de listas em `Item.java`, no mesmo branch, não faz mais falta. Não junte o branch inteiro.
- A última rodada desse branch falhou só no Invocador, que não chegou ao fim em 17 minutos. Causa não encontrada. A auditoria viu o robô travar no povoado Carn Dubh com o esqueleto do Necromante na porta: pode ser o mesmo caso.
- Se o robô fechar com `ArrayIndexOutOfBoundsException` em `buildDistanceMap`, é o defeito anotado em `ETAPA_A2_A3.md`, não um erro novo.

**Como o James quer (23/12, por voz)**

- Testes rápidos do mais importante, sem pular. O teste longo é um só, na revisão dele em 24/12.
- Publicar no `main` quando passar, sem perguntar a cada etapa. Junte o `main` atual antes. Um commit por assunto, para dar para desfazer.
- A partida atual dele pode se perder. O teste do salvamento não pode ser pulado.
- Consultar se algo ameaçar mods, assinatura ou publicação. D1 e E1 mudam o que aparece na tela.
- Resposta em português simples, sem código.

**Testes rápidos sugeridos**

- Forçar cada tipo de falha e ver o nome certo e o vermelho no relatório. Cada ensaio precisa falhar antes do conserto.
- Uma partida curta do robô com o Invocador e outra com outro personagem, contando decisões com o turno andando: precisa dar zero.

**Deixe para o teste geral** (some o seu à lista da seção 13 do registro)

- Rodada completa com os 11 personagens.
- 6 partidas longas do Invocador, da A2.
- Partida longa com muitos inimigos, da A3.
- Celular do James (Poco F3): sair e voltar no meio de luta (A1) e receber itens da cópia (A2).

**Limites**

- Não mudar equilíbrio, nomes de classe, formato da gravação nem o nome do release, do APK ou do `apk.yml`.
- A chave de assinatura fica como está. Não propor troca.

**Ao terminar**

1. Atualize `docs/IMPLEMENTACAO_AUDITORIA_2.md`.
2. Crie `docs/transferencias/ETAPA_A4.md` e `docs/transferencias/PROMPT_CONVERSA_04.md` (A5 e A6).
3. Rode `bash scripts/check.sh`, envie o branch, espere o GitHub ficar verde e publique.
