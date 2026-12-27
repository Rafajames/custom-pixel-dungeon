# Invocador

## Pronto (main)
- **Especial: Elo de Almas** (24/12, `SoulLink`, só sem subclasse): por 5 turnos os aliados à vista recebem o dano no lugar dele.
- Poderes no menu do **Sino dos Pactos**, liberados por nível.
- **Cópia do Pacto** (`PactCopy.java`): cópia do herói com aura verde girando; Invocar Aliado = 1
  (50% da vida), Exército = 2 (30%); máx. 2 (James, 24/12: "3 fica muito roubado"). Bate 80% do herói e só dá para invocar sem cópia viva (James, 24/12). Explora sozinha (anda em tempo real), o herói vê o que
  ela vê, luta, pega e usa itens.
- Itens da cópia (James): usa só poção de cura e de velocidade; **nunca** força nem melhoria (vão
  para o herói); não equipa nada sozinha (ver abaixo); carrega o resto e entrega quando o herói toca nela;
  ao morrer deixa no chão o que carregava; abre portas e baús com as chaves dela; não faz missões.
- Na entrega (`PactCopy.interact`) o herói fica ocupado desde a primeira linha (`h.busy()`). Não tirar: sem isso o jogo
  fecha ou perde item. O `CopyCheck` do teste rápido confere.
- Talento **Mestre dos Pactos** na faixa 3 desde 24/12 (antes não aparecia): +15% de dano dos poderes por ponto, até 30%.
  O Necromante passa de +25% para +55%.

- O passo livre da cópia (`Sprite.update`) só acontece com `Actor.holdTurns(0)`: não espera, só pula o quadro. Não tirar.
- Especiais com `SoulFx`: o gesto do herói leva retorno próprio (`operate(pos, ...)`). Sem ele o fim do gesto solta o herói
  antes de cobrar a energia. O `PowerCheck` acusa em qualquer poder ("heróiLivreAntesDeCobrar").

## Corrente do Pacto e Ataque Conjunto (27/12, em branch, visual aprovado pelo James, espera a 1.2)
- Faixas 3 e 5, no Invocador e no Doppelgänger. O **Necromante não recebe** (já tem 9): quem vira Necromante depois do nível 13 perde a Corrente.
- Pedem um aliado à vista, não curam nem dão escudo e não chamam mais aliados, para não deixar o personagem fácil de novo.
- Código em `SummonerPowers` (`chain`, `assault`); vitrine `poderes_SUMMONER`.

## Cópia equipada (publicada em 24/12, com ok do James)
- Pedido do James (24/12): olhos vermelhos, ele escolhe a build, no máximo 2 cópias, **mesmo menu do Fantasminha** só com
  um botão de postura a mais, e a **varinha no lugar da arma**, nunca as duas.
- O menu abre no Sino dos Pactos, em EQUIPAR CÓPIA (`WndPactCopy`). O equipamento fica com o herói (`PactGear`), como na
  Rosa Seca: a cópia cai e a próxima nasce equipada. Doppelgänger tem 2 equipamentos; os outros Invocadores, 1.
- Sem arma nem varinha, a cópia bate com a arma do herói (como sempre foi). Uma arma fraca deixa ela **pior** que sem nada.
- Varinha (`PactWand`): só as 12 que causam dano. As do jogo supõem o herói, então a cópia tem tiro próprio: 6 casas,
  80% do dano, 1 carga por tiro, 1 carga de volta a cada 10 turnos. Sem carga, bate de mão vazia. Nunca acerta aliados.
- Posturas: Ataque anda com o herói e luta; Defesa só luta com quem chega a 3 casas dele; Exploração é a de antes.
- Medido no nível 30, contra 1 inimigo (dano por turno, 2 cópias e companheiro): sem equipamento 52; arma +2 38, arma +9
  58; varinha +2 32, varinha +9 54. Com o ajuste de dano de 24/12 e talentos: 41 a 43, dentro
  da faixa dos outros personagens (41 a 53). Repetir: vitrine `equilibrio` com `JAMES_JEITO=exercito JAMES_VEZES=12`.
- Olhos: `tools/make_copia_olhos.py`.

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
- **Ajuste de 26/12 (no `main` desde 27/12):** esqueleto, Cavaleiro e companheiro do Sino com metade da vida, Invocar Aliado e Erguer Mortos 1,5 vez mais caros, metade da energia por golpe (`ClassEdge`). A cópia não mudou de vida. Do 28 ao 52: 0,07 antes, 0,15 a 0,22 depois; ainda o mais fácil.
- **Ajuste de 27/12 (versão 1.0):** metade da energia e do escudo dos talentos e subclasses, e 50% a mais de dano recebido (era 30%). Motivo: o Dreno saía umas 15 vezes por andar, curando e dando escudo. Agora morre perto da média do 53 em diante; do 28 ao 52 ainda um pouco menos. Números em `docs/notas/equilibrio.md`.
