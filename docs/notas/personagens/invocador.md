# Invocador

## Pronto (main)
- Poderes no menu do **Sino dos Pactos**, liberados por nível.
- **Cópia do Pacto** (`PactCopy.java`): cópia do herói com aura verde girando; Invocar Aliado = 1
  (50% da vida), Exército = 2 (30%); máx. 2 (James, 24/12: "3 fica muito roubado"). Bate 80% do herói e só dá para invocar sem cópia viva (James, 24/12). Explora sozinha (anda em tempo real), o herói vê o que
  ela vê, luta, pega e usa itens.
- Itens da cópia (James): usa só poção de cura e de velocidade; **nunca** força nem melhoria (vão
  para o herói); equipa arma/armadura melhor; carrega o resto e entrega quando o herói toca nela;
  ao morrer deixa tudo no chão; abre portas e baús com as chaves dela; não faz missões.
- Na entrega (`PactCopy.interact`) o herói fica ocupado desde a primeira linha (`h.busy()`). Não tirar: sem isso o jogo
  fecha ou perde item. O `CopyCheck` do teste rápido confere.
- Talento **Mestre dos Pactos** na faixa 3 desde 24/12 (antes não aparecia): +15% de dano dos poderes por ponto, até 30%.
  O Necromante passa de +25% para +55%.

- O passo livre da cópia (`Sprite.update`) só acontece com `Actor.holdTurns(0)`: não espera, só pula o quadro. Não tirar.
- Especiais com `SoulFx`: o gesto do herói leva retorno próprio (`operate(pos, ...)`). Sem ele o fim do gesto solta o herói
  antes de cobrar a energia. O `PowerCheck` acusa em qualquer poder ("heróiLivreAntesDeCobrar").

## Falta (crítica de 15/12)
- Aliados demais sem ligação (Cópia, Companheiro do Sino com desenho de Gnoll, Legião da armadura).
- Onda de Impacto é um soco; melhor poderes de comandar aliados. Faixas 5 e 6 vazias.
- Ícones de Invocar Aliado/Exército são fantasmas mas aparece a cópia do herói. Arma = cajado do Mago.
- James disse que ia sugerir mais melhorias.

## Subclasses Necromante e Doppelgänger (no main desde 23/12, com ok do James)
- O Necromante deixou de ser personagem: saíram a classe, a Lanterna das Almas, a Foice do Ceifador e os talentos dela.
  No lugar de Comandante e Ocultista entraram **Necromante** e **Doppelgänger**.
- **Necromante:** poderes do Invocador + Erguer Mortos, Dreno, Maldição, Explosão de Ossos e Ceifa, e as habilidades de
  armadura dele. **Especial só dela:** Cavaleiro de Osso (id 52, energia 100, um por vez, `KnightServant`).
- **Doppelgänger:** Exército de 2 cópias com almas douradas (o Invocador comum perdeu o Exército) e Troca de Lugar
  (id 53, energia 15).
- O especial entra sozinho no botão de ação ao escolher a subclasse (`SummonerPowers.onChoose`). Os poderes seguem
  liberando por nível; especiais já vêm na escolha.
- Efeito `SoulFx`: almas brotam do chão, giram, mergulham e o aliado sobe; o turno só passa quando ele está de pé.
- Desenhos: `tools/make_bone_knight.py`, `tools/make_summoner_subclass_icons.py`. Vitrine `cavaleiro` (`KnightShow`).
- Sino dos Pactos (James, 23/12): o gnoll **fica** como invocação básica (vale mais que o plano de 18/12). Desenho sombrio
  no `main` desde 23/12: chifres no Invocador e no Doppelgänger, crânio no Necromante (`tools/make_dark_bell.py`).
- Os Espinhos de Lava da Druida ficaram com o número 54: os números 52 e 53 são daqui.
