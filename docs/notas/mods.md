# Mods

## Pronto
- Mods que o James usa: Superior Knowledge v2, More Mobs v3, Modern Starter Pack v3, MorStor v2.
- Loja de mods lê `store/` do `main`.
- Corrigidos travamentos com inimigos de mod (13/12). Criar inimigo sempre por `Bestiary.create(nome)`.
- Mod que mescla mapa não troca andares do caminho (não encurta mais o jogo).
- A vila é sempre o começo, com ou sem mod.
- Desligar um mod com save que tem inimigo dele: o inimigo some do save e o jogo carrega (16/12).
  `CustomMob.isMissing`; Level/Stasis/Ratmogrify descartam. AutoTest "save com inimigo de mod desligado".
- Erros engolidos agora vão para `erros.txt` (pasta dos saves) via `ErrorLog` (SPD-classes);
  `Game.reportException` grava lá. O AutoTest lista no fim ("AVISO erros registrados").

## Falta
- Mod que cria andares com nome próprio (não "merge"): desligar com o save num andar dele ainda pode travar.
- Não há tela para ver o `erros.txt` no celular (no PC dá para abrir o arquivo).
