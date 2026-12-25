# Mods

## Pronto
- Mods que o James usa: Superior Knowledge v2, More Mobs v3, Modern Starter Pack v3, MorStor v2.
- Loja de mods lê `store/` do `main`.
- Os inimigos do More Mobs, do Exotic Dungeon e do Little Dragons! já fazem parte do jogo (`assets/mobs/`). Desde 25/12
  a ficha do jogo vale mais que a do mod (`JsonConfigRetriever.mobFile`), senão o mod ligado desfaz os ajustes de força.
- More Mobs v3 tinha 15 dos 19 arquivos com vírgula faltando: com ele ligado, Goblin, Brigão, Anão Blindado, Mestre, Noob,
  Popeteer, Torreta e Dragão não nasciam. Consertado na v4 (25/12). `scripts/check.sh` confere todo JSON do jogo, dos mods e dos zips.
- Loja depois de mexer num mod: `python3 tools/make_store.py "Nome do Mod"` (sem nome refaz todos).
- Corrigidos travamentos com inimigos de mod (13/12). Criar inimigo sempre por `Bestiary.create(nome)`.
- Mod que mescla mapa não troca andares do caminho (não encurta mais o jogo).
- A vila é sempre o começo, com ou sem mod.
- Desligar um mod com save que tem inimigo dele: o inimigo some do save e o jogo carrega (16/12).
  `CustomMob.isMissing`; Level/Stasis/Ratmogrify descartam. AutoTest "save com inimigo de mod desligado".
- Erros engolidos agora vão para `erros.txt` (pasta dos saves) via `ErrorLog` (SPD-classes);
  `Game.reportException` grava lá. O AutoTest lista no fim ("AVISO erros registrados").

- Save num andar que só existia no mod desligado: herói volta ao começo (InterlevelScene.restore).
- Tela Sobre tem botão "Erros (N)": mostra os 8 mais novos e deixa apagar.
