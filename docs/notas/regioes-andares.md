# Regiões e andares

## Pronto (main)
- **137 andares** no caminho principal (vila = andar 1). Vários andares dividem a mesma profundidade;
  o número mostrado é `Dungeon.floorLabel`, não `depth` (fonte: `Floors.java`).
- **5 regiões** (chefes nos andares 27, 52, 78, 105, 136), cada uma com 5 ou 6 **mini regiões** de
  tema próprio (26 no total). Plano completo: `docs/regioes/plano-regioes-decisoes.md`.
- **Menu dos andares**: mapa-múndi animado (nível 1) e mapa da região (nível 2), herói andando no
  caminho (`Regions.java`, `WndWorld`, `WndRegion`). Abre pelo portal da vila.
- **Trava**: a região só abre depois do chefe da anterior; dentro dela, só até a mini região mais funda alcançada.
- Mod que mescla mapa não encurta mais o caminho (bug do fim no andar 27, corrigido 14/12).

- **Salas das portas de cristal** (27/12, em branch, espera a próxima versão): a de escolha do Shattered atual (`CrystalAislesRoom`: 3 poções,
  3 pergaminhos, 3 chaves) e a antiga (`CrystalPathRoom`, abre tudo). O James quer as duas, mas nunca na mesma fase: elas dividem o mesmo
  lugar no sorteio (`SpecialRoom.createRoom`), metade das vezes cada uma. Por isso a nova já aparece em partida começada.

## Preferências do James
- O jogo tem **mais de 100 andares**: não tratar o 27 como fim.
- Celular em retrato; fonte e janelas do próprio jogo.

## Falta
- Etapa F do plano: entradas extras da dungeon mundial.
