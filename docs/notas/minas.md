# Minas do Ferreiro

## O que o James pediu (27/12)
- Trazer as minas do Ferreiro do Shattered, **uma por região**. A 4ª região fica de fora (já tem a missão da faixa 4).
- Ordem escolhida pelo Claude: cristais na 1ª, gnolls na 2ª, fungos na 3ª. Fungos ficou pela metade no original:
  parte seria criação nossa. A 5ª região está sem decisão (o cofre dos anões foi só uma sugestão).
- Uma mina de cada vez, com prévia aprovada antes da seguinte.

## Mina dos cristais: aprovada pelo James e publicada na versão 1.4 (27/12)
- O Ferreiro da vila inicial tem a opção "Mina dos Cristais", fora da fila de missões. Ele empresta a picareta e diz o
  andar. Um alçapão aparece lá (um andar comum da floresta, do 18 ao 22).
- Na mina, tocar na rocha, no ouro ou no cristal já cava. Quebrar um cristal quebra os vizinhos. Cavar rocha dá fome.
- Moradores: fragmentos que atiram luz, três guardiões que caem e se levantam, e o cristal gigante, que só a picareta fere.
- Vida e dano são os do Shattered, sem o aumento por andar. Difícil e Pesadelo continuam valendo.
- Crédito: 50 por pedaço de ouro (até 40) e 1000 pelo gigante. Picareta 250 (grátis com 2500 ou mais), 10 fragmentos
  por 1000 (sobe 1000 a cada compra), peça Rara à escolha entre quatro por 2000, ou tudo em ouro.

## Mina dos gnolls: aprovada pelo James e publicada na versão 1.5 (28/12)
- Quem dá a missão é Goban, um ferreiro novo em Carn Dubh (vila da 2ª região). O alçapão fica no andar 34.
- As passagens entre as salas estão desmoronadas: pedra solta mostra onde cavar.
- Sapadores atiram e derrubam pedras (a marca vermelha avisa antes) e protegem os guardas de lança. Barricada segura o
  teto. As armadilhas e as pedras machucam os gnolls também.
- O Geomante dorme numa casca de pedra. Três golpes de picareta o acordam; ele foge abrindo túneis e só apanha depois
  de perder a casca e o sapador que estiver com ele.
- Mesmas recompensas e o mesmo crédito da mina dos cristais, contados à parte, com outra picareta emprestada.
- Força (escolha do Claude): vida e dano cerca de metade a mais que no Shattered, porque aqui ela vem mais tarde no jogo
  (`Mines.Kind.extra` e `damage`). Não foi medida com um herói de verdade.
- Conserto que veio junto: inimigo que dorme e não pode acordar (guardião de cristal fora de alcance, com medo ou
  veneno) não gastava o turno e travava o jogo. Vale também para a mina já publicada na 1.4.

## Mina dos fungos: aprovada pelo James e publicada na versão 1.6 (28/12)
- Quem dá a missão é Eithne, que já era a ferreira de Caer Rhew (vila da 3ª região). O alçapão fica num andar comum perto do 57.
- Veio do Shattered: o mapa, as sentinelas de veneno, as aranhas e o mato de cogumelos. Lá ela nunca entrou no jogo.
- É criação nossa (o original só promete na fala do ferreiro): os seis nós nas paredes e a luta do cogumelo gigante. Com
  três nós vivos ou mais ele não apanha; cada nó que sobra tira um quinto do dano e o cura quando ele não vê o herói. Ele
  ergue raízes nas casas marcadas de vermelho (dano e 3 turnos preso) e chama duas aranhas com 2/3 e com 1/3 da vida.
- Quebrar um nó chama as aranhas da mina. A morte do gigante mata as sentinelas. A sentinela se cura fora da vista.
- Desenhos nossos (`tools/make_fungos.py`): sentinela, gigante e nó. Os do original são um cogumelo do chão ampliado;
  as cores são as mesmas dos cogumelos das cavernas.
- Força (escolha do Claude): vida e dano entre 75% e 90% a mais que no Shattered. Não foi medida com um herói de verdade.

## Escolhas do Claude, a confirmar com o James
- Dá para sair e voltar à mina até entregar o ouro (no original é uma vez só).
- O Ferreiro não reforja nem endurece itens aqui: isso já é da nossa Forja.
- A picareta do troll das cavernas e a do Ferreiro são separadas: uma missão não gasta a da outra.

## Para quem for mexer
- `james/Mines` (missão, alçapão, cavar; cada mina é um `Kind`), `james/WndMineRewards`, `levels/MiningLevel`,
  `levels/GnollMiningLevel`, `levels/FungiMiningLevel` (nós), `actors/mobs/Fungal*`, `levels/rooms/quest/`, `actors/mobs/Crystal*` e `Gnoll{Guard,Sapper,Geomancer}`. O cenário sai de `tools/make_mina.py PASTA_DO_SHATTERED`.
- `Terrain.MINE_CRYSTAL` e `ENTRANCE_SP` usam os números do Shattered. Muro que pode mudar durante o jogo redesenha
  também a fileira de cima (`Mines.refresh`).
- Vitrines `mina`, `mina_gnoll` e `mina_fungo`; teste rápido em `MineCheck`.
