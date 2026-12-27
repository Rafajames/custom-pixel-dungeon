# Minas do Ferreiro

## O que o James pediu (27/12)
- Trazer as minas do Ferreiro do Shattered, **uma por região**. A 4ª região fica de fora (já tem a missão da faixa 4).
- Ordem escolhida pelo Claude: cristais na 1ª, gnolls na 2ª, fungos na 3ª. Fungos ficou pela metade no original:
  parte seria criação nossa. A 5ª região está sem decisão (o cofre dos anões foi só uma sugestão).
- Uma mina de cada vez, com prévia aprovada antes da seguinte.

## Mina dos cristais: pronta no branch, esperando o ok do James
- O Ferreiro da vila inicial tem a opção "Mina dos Cristais", fora da fila de missões. Ele empresta a picareta e diz o
  andar. Um alçapão aparece lá (um andar comum da floresta, do 18 ao 22).
- Na mina, tocar na rocha, no ouro ou no cristal já cava. Quebrar um cristal quebra os vizinhos. Cavar rocha dá fome.
- Moradores: fragmentos que atiram luz, três guardiões que caem e se levantam, e o cristal gigante, que só a picareta fere.
- Vida e dano são os do Shattered, sem o aumento por andar. Difícil e Pesadelo continuam valendo.
- Crédito: 50 por pedaço de ouro (até 40) e 1000 pelo gigante. Picareta 250 (grátis com 2500 ou mais), 10 fragmentos
  por 1000 (sobe 1000 a cada compra), peça Rara à escolha entre quatro por 2000, ou tudo em ouro.

## Escolhas do Claude, a confirmar com o James
- Dá para sair e voltar à mina até entregar o ouro (no original é uma vez só).
- O Ferreiro não reforja nem endurece itens aqui: isso já é da nossa Forja.
- A picareta do troll das cavernas e a do Ferreiro são separadas: uma missão não gasta a da outra.

## Para quem for mexer
- `james/Mines` (missão, alçapão, cavar), `james/WndMineRewards`, `levels/MiningLevel`, `levels/rooms/quest/`,
  `actors/mobs/Crystal*`. O cenário sai de `tools/make_mina.py PASTA_DO_SHATTERED`.
- `Terrain.MINE_CRYSTAL` e `ENTRANCE_SP` usam os números do Shattered. Muro que pode mudar durante o jogo redesenha
  também a fileira de cima (`Mines.refresh`).
- Vitrine `mina`; teste rápido em `MineCheck`. Ao publicar, falta a linha no `docs/CHANGELOG.md`.
