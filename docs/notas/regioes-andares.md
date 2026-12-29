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

- **Salas das portas de cristal** (27/12, versão 1.4): a de escolha do Shattered atual (`CrystalAislesRoom`: 3 poções,
  3 pergaminhos, 3 chaves) e a antiga (`CrystalPathRoom`, abre tudo). O James quer as duas, mas nunca na mesma fase: elas dividem o mesmo
  lugar no sorteio (`SpecialRoom.createRoom`), metade das vezes cada uma. Por isso a nova já aparece em partida começada.

## Preferências do James
- O jogo tem **mais de 100 andares**: não tratar o 27 como fim.
- Celular em retrato; fonte e janelas do próprio jogo.

## Falta
- Etapa F do plano: entradas extras da dungeon mundial.

## Fases próprias da 4ª região (28/12, branch claude/project-thread-gs5prw, sem publicar)
- James: cada personagem com a sua, "como a Druida no bosque"; a faixa 4 é exclusiva da fase (quem pula fica sem), a coroa dá só
  armadura e poder; **talentos novos** por personagem (cartão, 28/12), ainda a aprovar.
- Feitas: Guerreiro (Arena do Rei), Besteiro (Fortaleza), Espectral (Vila na Neve). Código `james/Trials.java`, `TrialMobs.java`,
  `levels/TrialLevel.java`; vitrine `prova:WARRIOR` / `ARCHER` / `SPECTRAL`. Faixas 5 e 6 continuam pedindo a coroa (escolha do Claude).
- Faltam: os talentos novos e as fases dos outros (lista de que o James gostou: Mago, Ladino nos telhados, Caçadora, Duelista,
  Lutador, Invocador, Clérigo) e uma para o Alquimista, que ainda não tem ideia.
- James (28/12): todo aumento de dano novo vai até +30% no máximo (Torcida: 10/20/30%).
- Medido em 28/12 (8 heróis reais do 79 por classe, sem vida cheia; robô sem poderes, heróis sem poção de cura): 24 de 24 vitórias.
  Menor vida, no meio: Guerreiro 56%, Besteiro 41%, Espectral 42%; pior caso 12%, 24% e 18%. O portão não caiu nenhuma vez.
  Repetir: `JAMES_MEDIR=<herói do 79> JAMES_VITRINE=prova:CLASSE`.
- PUBLICADO na 1.11 (James, 29/12: "Publique e encerre"): as três fases e 3 talentos novos por personagem na faixa 4
  (`james/TrialTalents`; ícones do próprio Shattered). Com fase própria, a coroa não dá talentos.
