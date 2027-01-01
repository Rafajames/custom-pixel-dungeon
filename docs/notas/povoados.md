# Povoados e missões

## Pronto (main, 13/12)
- 5 povoados, um por região: vila inicial, **Carn Dubh**, **Caer Rhew**, **Camulodun**, **Emain Ard**
  (`PovoadoLevel.java`, `Towns.java`). Moradores, missões e portal do chefe da região.
- Ficam entre o andar do chefe e a primeira mini região seguinte. Botão "Povoado" no menu da região.
- **Runista** (Mestre Teobaldo) na vila: missão de 2 pedras rúnicas dá a runa.
- **Pergaminho dos Três Mestres** (24/12, `Masters.java`): Dáire, o Taberneiro de Camulodun, pede 3 pedaços. Um eco de
  mestre (Guerreiro, Ladino, Mago) nos andares 85, 91 e 96. Ler o pergaminho dá 3 pontos de talento além dos 50.
- A Sacerdotisa fica só na primeira vila.
- **Portais novos** (publicados em 26/12 com ok do James): arco de pedra com redemoinho roxo
  e o herói sugado para dentro, como no vídeo que ele mandou. Desenho em `tools/make_portal.py`, prévia `vitrine=portais`.
  O portal demoníaco da arena do Lorde Demônio (`boss/Props`) é outra coisa e ficou como estava.
- **Sair pelo portal** (pedido do James em 01/01, aprovado no mesmo dia; versão 1.18): quem entra num portal e vai para uma vila sai pelo
  portal de lá, com clarão, nas cinco vilas. A Runa de Teleporte não é portal: continua deixando no lugar de chegada (escolha do Claude).

## Casas na vila antiga (até a 1.16; aprovadas pelo James em 31/12, versão 1.15)
- James: a alquimista e o Mestre Teobaldo com casa própria, aproveitando as vagas.
- Alquimista: casa comprida de piso de pedra, ao lado da forja. Teobaldo: casa da bola de cristal, ao lado do templo.
- Móveis copiados da própria vila (`tools/make_casas_vila.py`). Móvel dentro de casa usa o terreno `SIGN` (sólido e sem neve em cima).
- Continuam na rua: Padeira, Avaliador, Velho Anselmo e os outros. Não há mais casa vaga.

## Vila inicial grande (versão 1.17; prévia aprovada pelo James em 31/12)
- Pedido dele: vila maior, mais casas, casa vista por fora e o interior só ao entrar; saídas da vila; comida na taverna e na padaria, e
  a alquimista sem vender. **Sem nomes escritos nos lugares.** Os donos das casas ele deixou o Claude escolher.
- `tools/make_vila_maior.py` faz tudo (mapa 54x49, `dungeon/Vila_*.png`, `Vila_mapa.txt` e a `Town` do `dungeon.json`). As posições de
  moradores, portal e quadro estão repetidas em `Villager.ensure`, `Portal.ensure`, `Priestess.ensure` e `WndQuestBoard`.
- `james/Vila.java`: telhados por cima de tudo, somem na casa em que o herói está. Sem névoa na vila; tudo já conhecido.
- Chegada na praça (`CustomLevel.entrance`). O fim das estradas é a saída "superfície": avisa que não dá para sair ainda; com o Amuleto,
  termina o jogo.
- `james/Cozinha.java`: Taverneiro (ração, peixe e as bebidas) e Padeira (pastel e três tortas). Comida a preço de loja.
- Lojistas dentro de casa; os outros moradores na rua. Os desenhos `Town_*.png` antigos são a fonte do gerador: não apagar.
- Teste: `vitrine=vila`.

## Preferências do James
- Nomes sem acento no mapa (a fonte mostra "?" no "ú").

## Quadro de avisos (31/12, versão 1.16; James aprovou o da vila inicial e pediu nas outras sem prévia)
- Um em cada vila, perto do portal (`WndQuestBoard`; arte em `tools/make_quadro_vila.py`; nos povoados é o `Q` do mapa em `PovoadoLevel`).
  Lista as missões de `QuestLine`: quem pede, recompensa e andamento. Dá para aceitar ali; a entrega continua com o morador.
- Não lista minas, Grande Cajado, Pergaminho dos Três Mestres, resgates nem o Bosque da Druida. Teste: `vitrine=quadro`.

## Falta
- História de fundo mais rica de cada povoado (não pedida ainda).

## Revisão das missões (26/12, em branch; o James aprovou as 6 trocas no cartão)
"Chefe da região" é o que abre cada povoado: andares 27, 52, 78 e 105.

| Quem dá | O que pede | O que pagava | Vale a pena? | Como ficou |
|---|---|---|---|---|
| **Aldeia** | | | | |
| Ferreiro | 10 fragmentos | era 1 Pergaminho de Melhoria | Não: a troca direta já dava isso | **Feito:** Runa de Afiar |
| Ferreiro (martelo) | Achar o martelo com o gnoll do primeiro andar da masmorra | Varinha à escolha: raio, fogo ou gelo | Sim, ótima no início | Manter |
| Ferreiro (só Mago, nível 15) | 20 fragmentos e 1 Núcleo Arcano | Grande Cajado | Sim | Manter |
| Padeira | 3 carnes misteriosas | 1 comida e 1 Poção de Cura | Sim | Manter |
| Velho Anselmo | Vencer o mini chefe dos esgotos | 1 anel | Sim | Manter |
| Mestre Teobaldo | 2 pedras rúnicas | Runa de Teleporte | Sim | Manter |
| Fazendeiro (nova) | 8 ratos | 3 sementes e 1 comida | Sim | **Feito** |
| Pescador (nova) | Salvar Eila, a filha dele (andar 10) | 1 armadura rara | Sim | **Feito** |
| Bran, o Caçador (nova) | 15 gnolls (do 13 em diante) | 1 Pergaminho de Melhoria | Sim | **Feito** |
| Sacerdotisa (nova) | 3 velas: andares 8, 11 e 14 | 1 Ankh | Sim | **Feito** |
| Sacerdotisa (amuleto falso) | Libertá-la com o pergaminho do andar 30 | era nada | Não pagava | **Feito:** 1 Ankh abençoado |
| **Carn Dubh (depois do 27)** | | | | |
| Morag | Vencer 20 esqueletos (do 28 em diante) | 1 Pergaminho de Melhoria | Uma arma no lugar do pergaminho (James, 26/12) | **Feito:** Arma rara |
| Irmão Fergus | 1 Pergaminho de Remover Maldição | 1 anel | Sim | Manter |
| **Caer Rhew (depois do 52)** | | | | |
| Eithne, a ferreira | 15 fragmentos | 1 Pergaminho de Melhoria | Não: 10 fragmentos já dão um | **Feito:** Poção de Força |
| Lorcan | Vencer 15 gnolls brutos (do 53 em diante) | 1 varinha, quase sempre +0 ou +1 | Fraca nesse ponto | **Feito:** Varinha +3 garantida |
| Saoirse | 3 sementes | 2 Poções de Cura | Sim | Manter |
| **Camulodun (depois do 78)** | | | | |
| Capitão Cathal | Vencer 20 monges anões (do 85 em diante) | 1 artefato | Sim | Manter |
| Orla | 3 pergaminhos quaisquer | 1 Pergaminho de Melhoria | Sim | Manter |
| Lady Fionnuala | 600 de ouro | 1 Poção de Força | Barata demais com o ouro novo | **Feito:** Pedir 1500 de ouro |
| Dáire | 3 pedaços do pergaminho dos mestres (85, 91 e 96) | 3 pontos de talento | Sim, a melhor de todas | Manter |
| Anciã do Bosque (só Druida) | Ritual das 3 sementes | Quarta fileira de talentos | Sim | Manter |
| **Emain Ard (depois do 105)** | | | | |
| Rei Conaire | Chegar ao andar 130 | 2 Pergaminhos de Melhoria | Pouco para um pedido tão longe | **Feito:** Arma lendária |
| Cathbad | 3 poções quaisquer | 1 artefato | Sim | Manter |
| Scáthach | Vencer 25 súcubos (do 106 em diante) | 1 anel, quase sempre +0 ou +1 | Fraca nesse ponto | **Feito:** Anel +4 garantido |
| **Resgates na masmorra** | | | | |
| Eila (10) | Vencer as aranhas | 2 Poções de Cura | Sim | Manter |
| Irmão Cadoc (30) | Tirar a chave do carcereiro | 1 Remover Maldição | Fraca | **Feito:** 1 Pergaminho de Melhoria |
| Ronan (61) | Quebrar o gelo | 15 fragmentos | Sim | Manter |
| Ysolde (87) | Quebrar 3 cristais | 1 Pergaminho de Melhoria | Uma arma no lugar do pergaminho (James, 26/12) | **Feito:** Arma épica |
| Tam (119) | Vencer 4 sombras | Diário do Aldric | É história, sem prêmio | Manter |

As quatro missões do Shattered original (Fantasma, Fabricante de Varinhas, Ferreiro das cavernas e Diabrete) já pagam bem e ficam iguais.

As armas de recompensa (`Prize`) combinam com a classe (para o Mago, uma varinha), já vêm identificadas e chegam com o mesmo nível da melhor arma do herói (mínimo +3, +6 e +10). Esse nível de presente não rende fragmentos na Bancada, nem o da arma antiga. Cadoc e Orla continuam pagando 1 Pergaminho de Melhoria cada; os achados e comprados não mudaram.

Missões de matar (James, 26/12: "mais específica, tipo um inimigo específico"): só conta o inimigo pedido, com as variantes dele, desde que a missão foi aceita. Cada morte aparece no registro do jogo. Se um mod tirar esse inimigo da região, vale qualquer um, para a missão nunca ficar impossível.

## Em andamento (26/12, James)
- **Missões sem ordem** (James, 31/12: "têm que poder ser iniciadas, sem precisar ter finalizado outra antes"): todas as missões
  de todas as vilas ficam abertas desde o começo e podem andar juntas (`QuestLine`). Troca a fila de 26/12, uma por vez. Os três pedidos da
  alquimista também abrem juntos, e o Mago vê o Grande Cajado ao lado da outra missão do Ferreiro. Quem paga diz quem mais tem um
  pedido. Versão 1.15, sem prévia a pedido dele; teste em `vitrine=missoes`.
- **Runa de Teleporte** (publicada em 27/12): 300 turnos por carga (eram 60). Só com as 10 cargas ela abre o menu das vilas (`WndRuneTown`):
  ida sem volta, gasta as 10, não abre durante a luta com um chefe. Gastar todas foi escolha do Claude.
  James, 27/12: ir à vila é só uma opção. No menu, o uso comum vem primeiro e há um "Agora não"; fechar não gasta nada. Continua vindo do Mestre Teobaldo.

## As outras quatro vilas (versão 1.18; arte do Gemini pedida pelo James, prévia aprovada em 01/01: "Perfeito")
- Carn Dubh, Caer Rhew, Camulodun e Emain Ard desenhadas do zero: 33 construções com interior, telhado que some, moradores com roupa própria.
  **Sem nomes escritos nos lugares.** Quem mora em cada casa foi escolha do Claude.
- `python3 -W ignore tools/vilas/jogo.py [PASTA_DE_PRÉVIA] [vila…]` faz tudo: `dungeon/<Vila>_tiles.png` (chão), `_walls.png` (por cima do herói),
  `_telhados.png`, `_mapa.txt` (por onde se anda, casas e lugares) e `sprites/chars/james_v_povoados.png`. Ele avisa se alguém ou alguma
  porta ficou sem caminho. Peças em `pecas.py`, interiores em `interiores.py`, um arquivo por vila. Prévia só por fora: `montar.py PASTA`.
- No jogo: `james/Vila.java` lê o mapa e desenha os telhados; `levels/PovoadoLevel.java` monta o andar. Letras dos lugares: E chegada, X descida,
  P portal, Q quadro, 1 a 7 moradores, M vendedor.
- Portões, ponte e estrada: o herói vê só o aviso de que ainda não dá para sair (com ou sem o Amuleto).
- Teste: `vitrine=vilas` (caminho até todo mundo, entra em cada casa, quadro, portão e descida).
