# Publicação, CI e testes

## Como funciona
- `main` é o jogo pronto e o **único** que publica: `apk.yml` gera `pixel-james.apk` (e o zip de PC)
  no release **`latest`**. O app procura atualização ali: **não mudar o nome do release nem do arquivo.**
- Branches de trabalho `claude/...`. Publicar com `tools/ciclo.sh rapido publicar` (teste dos andares
  no CI e avança o `main`). `completo` joga os 137 andares (para mudanças em mapas).
- `teste.yml` roda teste rápido em todo push; com `vitrine=<nome>` grava prévias no branch `relatorio`.
- Anotar mudanças em `docs/CHANGELOG.md` (vira a tela de Mudanças do jogo).
- Branches antigos viraram etiquetas `arquivo/*`. `original` = jogo sem mudanças do James.
- Detalhes: `docs/FLUXO.md`, `docs/TESTES.md`.
- Ferramentas de teste e cenas de prévia (`AutoTest`, `Explorador`, `*Show`) ficam em `james/testes/`.
- Checagem rápida antes de encerrar: `bash scripts/check.sh` (scripts, JSON, links das notas; sem Maven). `CHECK_FULL=1` também roda os testes Java, mas só funciona onde o Maven é liberado (o CI faz isso).
- Permissões e segredos do Claude: `.claude/settings.json` (bloqueia ler chaves e `git reset --hard`, força push e apagar branch; pedir ok para `push` no `main`). `.github/CODEOWNERS` marca os arquivos críticos.
- **Mudou custo, dano, cura, duração ou dono de um poder de propósito?** Mude também no teste, no mesmo envio: `PowerTableTest.kt` (custo, nome, dono) e `james/testes/PowerCheck.java` (dano e efeito, também dos especiais de cajado). Sem isso o GitHub fica vermelho.
- `JAMES_PODERES=20` no teste dos andares pula os andares e repete só as medidas dos poderes e o salvar e abrir.
- Zero testes executados é falha, no `core:test` e no teste dos andares.

## Limites do Claude aqui
- O APK só é montado no CI (o repositório do Android é bloqueado). O Maven Central abriu em 22/12: tirando os módulos `android` e `ios` numa cópia, dá para compilar e jogar a versão de PC aqui.
- Push de branch funciona; apagar branch/etiqueta e mexer em configurações do repo não.
- Artefatos do Actions bloqueados: usar `relatorio` ou o release.
- `teste.yml` às vezes falha com "textura nao carregou": rodar de novo uma vez.
- Classe que parece sem uso pode ser criada pelo nome, por mapa ou mod: `levels/`, `items/`, `actors/mobs/`,
  `plants/`, armadilhas. Por isso `LastShopLevel`, `DeadEndLevel` e `MerchantsBeacon` ficam.
- Código: nada de APIs do Java 8 (`java.util.function`), minSdk 19.

## Jogador de testes (rodada por personagem)
- `jogador.yml` roda só pelo botão (o James desligou a rodada da madrugada em 23/12; não religar). Resultados no branch `jogador-resultados` (`ultimo/`, `rodadas/`, `conferencia/` para rodadas de outro branch). As cópias para o James ficam em `/mnt/project-files/jogador/noturna_DD-MM/`.
- Para rodar só alguns personagens: campo `classes` (ex.: `ARCHER,CLERIC`); `minutos` (padrão 120).
- Elemental (virou Druida) e Necromante (subclasse do Invocador, 23/12) não existem mais como personagens.
- **Como cada partida terminou** (24/12): `resumo.txt` e `situacao.md` abrem com "RODADA COMPLETA" ou "RODADA INCOMPLETA" e um motivo por personagem: concluída, herói morreu de vez, jogo travado, memória cheia, o jogo fechou, erro do robô, download recusado, não abriu, sem resultado. Só "concluída" fica verde. Quem decide é `tools/jogador_situacao.py` (`--teste` confere os casos).
- Os números de uma partida que não terminou bem não servem para equilíbrio. O Lutador de 23/12 (andar 72) é um caso: foi erro do robô.
- O robô só age com os turnos parados e na vez do herói (`Actor.holdTurns` e `Actor.isActing`). Código novo no `Explorador` entra depois desse ponto.
- "PULOU O ANDAR" é o robô que não achou caminho (antes aparecia como "TRAVOU"). Não é jogo travado.
- Muitos jobs juntos tomam erro 429 do Maven Central: o início é espalhado e a compilação tenta 7 vezes. Erro de compilação não repete.
- Erro de lista no fogo (Burning percorrendo a mochila ao mesmo tempo que outra thread) foi corrigido com uma cópia da lista (21/12).
- Uma rodada só varia muito (Clérigo e Caçadora morreram no 80 e no 56 num dia e chegaram ao 137 no outro): olhar 3 rodadas antes de mexer em equilíbrio.
