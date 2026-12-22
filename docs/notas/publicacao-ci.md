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

## Limites do Claude aqui
- O APK só é montado no CI (o repositório do Android é bloqueado). O Maven Central abriu em 22/12: tirando os módulos `android` e `ios` numa cópia, dá para compilar e jogar a versão de PC aqui.
- Push de branch funciona; apagar branch/etiqueta e mexer em configurações do repo não.
- Artefatos do Actions bloqueados: usar `relatorio` ou o release.
- `teste.yml` às vezes falha com "textura nao carregou": rodar de novo uma vez.
- Classe que parece sem uso pode ser criada pelo nome, por mapa ou mod: `levels/`, `items/`, `actors/mobs/`,
  `plants/`, armadilhas. Por isso `LastShopLevel`, `DeadEndLevel` e `MerchantsBeacon` ficam.
- Código: nada de APIs do Java 8 (`java.util.function`), minSdk 19.

## Jogador de testes (rodada por personagem)
- `jogador.yml` (botão ou agendado 07:00 UTC = 03:00 de Manaus). O GitHub atrasa o agendamento em 4 a 6 horas. Resultados no branch `jogador-resultados` (`ultimo/`, `rodadas/`, `conferencia/` para rodadas de outro branch). As cópias para o James ficam em `/mnt/project-files/jogador/noturna_DD-MM/`.
- Para rodar só alguns personagens: campo `classes` (ex.: `ARCHER,CLERIC`); `minutos` (padrão 120).
- Por enquanto Elemental e Necromante ficam de fora das rodadas (James, 20/12): saem juntos numa mesma atualização.
- Muitos jobs juntos tomam erro 429 do Maven Central: o início é espalhado e a compilação tenta 5 vezes. Job sem "JOGADOR fim" aparece como falha.
- Erro de lista no fogo (Burning percorrendo a mochila ao mesmo tempo que outra thread) foi corrigido com uma cópia da lista (21/12).
- Uma rodada só varia muito (Clérigo e Caçadora morreram no 80 e no 56 num dia e chegaram ao 137 no outro): olhar 3 rodadas antes de mexer em equilíbrio.
