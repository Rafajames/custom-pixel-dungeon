# Equilíbrio, dano e modos

**Versão única (27/12), no `main`:** toda a dificuldade nova (1 ao 137), os andares puxados e as outras frentes saíram juntas, com a
aprovação do James (26/12: "Faça conforme você achar melhor, você tem minha aprovação. Depois eu vou conferir tudo"). As seções abaixo que
dizem "sem publicar", "em branch" ou "esperando o ok" foram escritas antes disso: valem pelos números, não pelo estado.

## Novidades do Shattered 4.0: antes x depois (01/01/2027, no branch `claude/project-thread-i8yscq`)

- Robô, 12 personagens, 2 sementes, cinco trechos, mesmos heróis guardados: 240 partidas (main 1.18 x branch). Nenhuma fechou nem travou na medição que vale.

| Andares | Vida perdida por andar | Dano levado por inimigo morto |
|---|---|---|
| 1 a 26 | -12% | -2% |
| 28 a 52 | -6% | -6% |
| 53 a 78 | -14% | -16% |
| 79 a 105 | -6% | +4% |
| 106 a 136 | -11% | -6% |
| Todos | -10% (erro: -15 a -4) | -5% (erro: -11 a 0) |

- **O dano novo dos inimigos já é pago pelos itens e poderes que ficaram mais fortes.** Por isso não há defesa extra para todos.
- **Besteiro:** foi o único que piorou nas duas contas (+10% e +13%, ainda dentro do erro): dano recebido de 120% para 110% (`ClassEdge.takenPercent`).
  Conferido em 10 partidas: dano por inimigo morto 13,9 antes, 15,7 com as novidades, 14,0 com o ajuste.
- Duelo (força contra alvo parado): Alquimista +35%, Ladino +20%, Duelista +14%; os outros dentro do acaso do teste.
- Quem mais ganhou: Ladino -26%, Invocador -22%, Duelista -15% de vida perdida por andar.
- A Druida que pega o pó de cadáver e não entrega morre 12 vezes por andar: é o robô que não larga o item, não é o jogo.

## Alquimista: medição e ajustes (28/12, versão 1.7)

- Robô: `testes/BotAlquimista.java`. Mortes por andar, mesmas regras para todos, em cinco trechos, heróis guardados. Alquimista: 16 partidas por
  mestre e trecho (sementes 401 a 408, em dois grupos de heróis guardados); os outros onze: 3 de cada (2 no 2 ao 27). Nenhuma das 394 partidas fechou.

| Andares | Outros onze (menor e maior) | Mestre das Misturas | Mestre dos Elixires | Elixires sem o ajuste só dele |
|---|---|---|---|---|
| 2 a 27 | 0,6 (0,2 a 1,3) | 0,5 (8, antes do ajuste) | 0,5 (8, antes do ajuste) | 0,5 |
| 28 a 52 | 2,2 (0,7 a 4,8) | 1,2 | 1,0 | 1,3 |
| 53 a 78 | 2,4 (1,2 a 4,3) | 2,3 | 2,2 | 3,1 |
| 79 a 105 | 2,9 (1,5 a 4,3) | 2,6 | 3,6 | 4,0 |
| 106 a 135 | 4,5 (2,2 a 6,8) | 3,0 | 3,9 | 4,3 |

- **O que mudou:** o frasco ácido encostado não perde mais a pontaria (era metade; antes disso ele dava 3,7 e 5,0 no 53 ao 78 e no 79 ao 105).
  Mestre dos Elixires: beber não gasta a vez e, com uma poção valendo, +15% de dano (`Tonic.ELIXIRIST`). Escolha do Claude.
- **Armadilha:** o herói guardado pesa muito (com um grupo os Elixires dão 4,5 no 79 ao 105; com o outro, 2,6). Comparar os dois mestres só com os mesmos
  heróis: `JAMES_SUBCLASSE=0` ou `1` troca a subclasse do herói guardado.
- O robô bebe umas 3 curas do alambique por andar (6 mortes de inimigo pagam uma). Não usa a coroa, nem Pressa, Levitação e Visão.
- **Ponto de atenção** (Duelo, nível 30, build de ataque, 14 turnos, 1 inimigo): só com o ácido os dois batem 33 a 36 por turno; com o alambique cheio, Elixires 45 a 48
  e Misturas 96 a 99, contra 41 a 53 dos outros em 24/12. É uma arrancada: acaba com os frascos. Não mexido, porque nas partidas ele fica na média.
- Números e heróis: `/mnt/project-files/jogador/alquimista_28-12/`.

## Versão 1.2: medição e ajustes (27/12, no `main`, com o ok do James)

- Mortes do robô por andar, onze personagens com o mesmo peso, heróis guardados. "1.1": sementes 321 a 323. "1.2": tudo junto (poderes novos, armas da
  Duelista, ajustes abaixo), mapas novos, sementes 331 a 333, commit 6aadb45. 292 partidas nas duas medições, nenhuma fechou nem travou.

| Andares | 1.1 | 1.2 | Meta sugerida (do Claude) |
|---|---|---|---|
| 2 a 27 | não medido | 0,6 (1 partida de cada) | 1 |
| 28 a 52 | 1,4 | 2,2 | 2 |
| 53 a 78 | 2,8 | 2,4 (nada mudado: acaso das partidas) | 3 |
| 79 a 105 | 2,3 | 3,1 | 4 |
| 106 a 137 | 4,8 | 4,2 (nada mudado) | 5 |

- **O que mudou** (`Scaling.EASE`): pontos 30 e 51 com +6% de vida e +11% de dano; pontos 79 a 105 com +10% de vida e +12% de dano. Motivo: o 79 ao 105 estava
  mais fácil que o 53 ao 78.
- **A coroa com a arma não mudou a dificuldade** (1.0 e 1.1 dão o mesmo).
- **Invocador, 28 ao 52:** o 0,4 de 3 partidas era acaso. Com 8 partidas, Necromante 0,9 e Doppelgänger 0,7 na 1.1; na 1.2, 1,1 (8) e 0,7 (3). Continua mais fácil
  que a média, como o Espectral (0,6) e o Lutador (0,7). Testado e descartado, porque quase não mudava: aliados batendo 30% menos, Dreno curando 60% menos,
  dano recebido 175%. Do 79 em diante ele já morre mais que a média (4,9 e 5,9): não enfraquecer mais.
- **Quem mais sofre no 28 ao 52:** Clérigo 4,8, Ladino 4,6 e Caçadora 3,3. Três partidas de cada: o acaso ainda pesa (o Ladino deu 0,8 e 2,2 nas medições anteriores).
- **Espectral com os poderes novos:** o robô aprendeu a guardar energia e usa a Névoa e a Queda dezenas de vezes por partida. 79 ao 105 1,1 com e sem eles;
  106 ao 137 3,2 com e 2,9 sem (6 partidas de cada). Não ficou mais fácil.
- **Armas da Duelista** (2 partidas por arma e trecho; 28 ao 52, 53 ao 78, 79 ao 105): luvas 1,9, 3,9, 3,6; foice pequena 2,2, 2,3, 2,6; adaga 1,3, 2,2, 2,1;
  porrete 1,1, 1,7, 1,9; katana de gelo 0,9, 2,1, 1,8; trovejante 0,6, 1,5, 1,7; martelo 0,6, 1,1, 1,5; foice vampírica 0,3, 0,4, 0,6. Sem arma escolhida, 0,8, 4,9, 2,4.
  A Lâmina de Aldric não foi medida (só cai no último andar).
- **Foice vampírica:** não é a habilidade (sem ela, 0,4, 0,6, 0,7), é a cura de um terço do golpe, em qualquer personagem (Ladino 0,4 e Guerreiro 0,6 no 53 ao 78).
  Com um sexto, 0,3, 0,6, 1,9; com um décimo, 0,4, 1,0, 0,8 (Duelista e Ladino). Ficou um décimo: segue entre as melhores.
- Robô: `JAMES_ARMA='Weapons$IceKatana'` joga o trecho com a arma escolhida. Números: `/mnt/project-files/jogador/versao-1.2_27-12/partidas.csv`.

## Invocador e Druida (27/12, com o ok do James para publicar na 1.0)

- **Causa do Invocador fácil:** o Dreno saía umas 15 vezes por andar (28 ao 78). Cada vez curava e, pela Runa Protetora, dava um escudo novo. A energia
  vinha dos talentos e das mortes, que o corte de 26/12 (`SUMMONER_HIT_ENERGY`) não alcançava.
- **O que mudou** (só ele): Canalizar 5 -> 3 de energia por ponto; energia por morte pela metade (Necromante 10 -> 5, Doppelgänger 6 -> 3, Reforço 6 -> 3);
  Runa Protetora, Círculo Arcano e Filactéria com metade do escudo; dano recebido 130% -> 150%. Diminuir a vida dos aliados não mudou as mortes: ficou como estava.
- Mortes do robô por andar, heróis guardados (`herois_novos`). "Antes" na 1051; "depois" com o main da 1058, sementes 321 a 328 (Doppelgänger e Druida até 326):

| Trecho | Necromante antes | Necromante depois | Doppelgänger antes | Doppelgänger depois | Druida (sem mudar) | Média dos outros nove |
|---|---|---|---|---|---|---|
| 28 ao 52 | 0,3 | 0,7 | 0,8 | 0,5 | 1,8 | 1,4 |
| 53 ao 78 | 1,5 | 2,7 | 1,3 | 2,2 | 2,5 | 2,2 |
| 79 ao 105 | 0,8 | 2,5 | 0,8 | 2,3 | 1,9 | 2,4 |
| 106 ao 135 | 1,8 | 4,2 | 1,2 | 3,4 | 5,0 | 4,9 |

- "Antes" do Necromante e a Druida da 1051: 8 partidas; Doppelgänger 4; os outros nove, 3 de cada (na 1051, sem o teto de 80%).
- **Do 28 ao 52 o Invocador ainda morre menos que a média**, como o Espectral (0,6) e o Guerreiro (0,9). A diferença entre 0,8 e 0,5 no Doppelgänger é acaso das partidas.
- **Druida: nada mudado.** Na 1051 ela deu 1,8, 2,5, 2,3 e 4,0, perto da média: o que a fazia morrer mais era o robô. A proposta de +1% por nível fica descartada.
- Robô: poder que não sai não gasta mais a vez, e `JAMES_SUBCLASSE=1` joga com a segunda subclasse (Doppelgänger).

## Coroa com a arma e bônus nas cópias (27/12, versão 1.1, com o ok do James)

- Dano médio da coroa, soco antes e arma agora (nível 30 com arma +9; nível 50 com +12), antes do fator `ClassEdge.crown`: Besteiro 55 e 41; 88 e 63 (fator 1,35).
  Espectral 24,7 e 43,5; 39,6 e 60 (0,6). Invocador 30,3 e 29; 48,4 e 40,4 (1,1). Lutador igual, porque o soco dele já conta as luvas.
- O ajuste do Invocador da 1.0 continua valendo. Mortes do robô por andar, sementes 321 a 326, heróis guardados:

| Trecho | Necromante na 1.0 | Necromante agora | Doppelgänger na 1.0 | Doppelgänger agora |
|---|---|---|---|---|
| 28 ao 52 | 0,7 | 0,5 | 0,5 | 0,6 |
| 53 ao 78 | 2,7 | 2,5 | 2,2 | 2,2 |

- A diferença está dentro do acaso das partidas. Do 79 em diante não foi medido de novo.

## Quatro poderes novos (27/12, versão 1.2)

- Mortes do robô por andar, versão 1.1 e a mesma com os poderes novos, heróis guardados, sementes 321 a 326 (do 28 ao 52, 321 a 332):

| Trecho | Espectral antes | Espectral depois | Doppelgänger antes | Doppelgänger depois |
|---|---|---|---|---|
| 28 ao 52 | não medido | não medido | 0,6 | 0,7 |
| 53 ao 78 | 1,4 | 1,3 | 2,3 | 2,1 |
| 106 ao 135 | 3,1 | 3,5 | 3,3 | 3,6 |

- Todas as diferenças estão dentro do acaso das partidas. Ninguém ficou mais fácil nem mais difícil de forma visível.
- **Pouco provado no Espectral:** o robô usou a Névoa Gélida em 1 das 12 partidas e a Queda Espectral em nenhuma (até o 78 o herói fica no
  nível 34 a 36, e ela abre no 41). A força delas foi conferida só na vitrine. Do Invocador, a Corrente saiu em quase todas até o 78 e o Ataque Conjunto em 5 de 6 do 53 ao 78.

## Teto de um golpe (27/12, no `main` desde a versão 1058)

- Um golpe só tira do herói no máximo **80% da vida máxima** (`ClassEdge.blow`, chamado em `Char.damage`). De vida cheia ele sempre sobra vivo.
- Quem está com 80% da vida ou menos continua podendo morrer num golpe. Dois golpes seguidos também matam. Inimigos e aliados não têm teto.
- O que o escudo segura não conta: ele gasta primeiro, e o teto vale para a vida que sobra. O efeito Sinistro entra na mesma conta.
- Vale em todos os modos, Difícil e Pesadelo também. Motivo: o Gnoll Bruto do andar 65 (semente 205) que tirou 170 de 170.
- Teste: `AutoTest.blowCheck`. Sem o teto, o Bruto tira a vida inteira e o teste falha.

## Teste final do 106 ao 137 (27/12)

- **Passou.** 77 partidas com as onze classes, sem fechar nem travar. Quatro partidas salvas na versão 919 abriram e seguiram por mais de 30 andares.
- Olho do Vazio (121) atirava sem parar na última fase: agora cansa depois de dois raios.
- **Herói preso: nenhum caso.** Andar sem escada é arena de mini chefe (a escada abre com ele morto). Quando o robô desiste, o log diz
  `CAMINHO até a saída`: em 220 mapas, livre ou atrás de porta secreta.
- O erro de visão do teste do 1 ao 52 (`ShadowCaster`) ganhou um limite: quem está fora do mapa não vê nada naquele turno. A causa segue desconhecida.
  - Investigado de novo em 27/12 (branch `claude/project-thread-u1drmm`): a causa **não** foi achada. A posição era 1503 num mapa de 1344 casas, por um
    instante só, dentro de uma ação do robô. Mais 491 partidas da Druida do 28 ao 31 (439 delas na versão do erro, 199b207) não o repetiram.
  - Não foi reproduzido com a Runa de Teleporte (mais de mil saltos forçados por andar) nem alargando o instante, na chegada ao andar, em que o mapa já trocou e a posição não.
  - O limite segura: 10 posições inválidas forçadas passaram com ele e deram erro sem ele. Agora ele também grava no `erros.txt` quem pediu a visão
    ("viewer outside of the map"), e o robô escreve `CAMINHO DO ERRO`. Se voltar, comece por essas linhas, não por repetir partidas.

## Teste final do 1 ao 52 (27/12)

- **Passou.** 184 partidas do 1 ao 53 com as onze classes, em mapas novos (sementes 81 a 91 e, só com a Druida, 101 a 140):
  nenhuma fechou nem travou. 44 no candidato 199b207 e 140 no 194a554 (o mesmo com os dois consertos abaixo).
- Nenhum golpe direto tirou a vida inteira. O pior tirou 83% (Piranha, andar 50, Besteiro, semente 81).
- Mortes do robô por andar, onze classes (sementes 81 a 91): 2 a 10 com 0,6 a 0,7; 11 a 27 com 0,7 a 0,85; 28 a 52 com 1,9 (puxados 2,9).
- **Herói preso: nenhum caso de verdade.** O robô ainda pula uns 3 andares por partida. Nas 44 partidas com o mapa detalhado, a saída
  estava atrás de porta secreta só em andares que avisam ter segredos (52 de 52), ou o caminho passava por armadilha ou buraco à
  vista, que o robô não pisa. No 52, ele desiste do Mímico Sombrio quando o chefe se esconde de baú.
- Missões da vila inicial, avaliador, alquimista, fragmentos e runa com 10 cargas jogados pelas janelas do jogo. Dois defeitos
  consertados (194a554): a receita da alquimista ia para a mochila e a runa cheia não abria o menu na vila inicial.
- **Em aberto:** um erro interno apareceu uma vez (visão do herói fora do mapa, `ShadowCaster`, semente 82, Druida, andar 30). A
  partida continuou. Não voltou nas outras 183 partidas, e a causa não foi achada; no celular poderia fechar o jogo.

## Pronto (main)
- Jogo linear: herói e inimigos crescem juntos (`Scaling.java`). Por andar além da profundidade:
  vida +3,5%, dano +2%, acerto/esquiva +1,2%; do 51º andar extra em diante (perto do 65), um terço disso.
  Experiência por andar, não por inimigo (veja "Andares 11 a 137"). Dá nível ~30 no andar 70 e ~50 perto do 130.
- Faixas de talento 5 (nível 30) e 6 (nível 40).
- Armadura nunca zera o golpe do inimigo (mínimo 1).
- Itens próprios dentro da curva (`Balance.java`): armas de classe 2–15 (+1/+3), flechas 3–9, Armadura Ancestral 4–17.
- **Modo Difícil** (x1,3 vida/dano, +50% inimigos) e **Pesadelo** (x1,6, x2 inimigos), um ou outro.
- Opções do Modo James vêm **todas desligadas** (só efeitos de impacto e 2ª fileira ligados).
- **Cargas infinitas**: quando ligado, nada que gasta carga gasta (`Cheats.refill`). Item novo com
  carga própria precisa entrar lá. Alquimia ficou de fora de propósito.

## Pronto (16/12): armas do início e força
- **Armas iniciais crescem com a força** (`Strength.java`, `Weapons.Base`): Katana de Gelo, Adaga,
  Foice, Maça e as elementais batem como a arma de tier mais alto que a força aguenta
  (14 tier 3, 16 tier 4, 18 tier 5). Força 10 continua igual (2–15).
- **Arco Espiritual aceita Pergaminhos de Melhoria**: cada um soma +1 no mínimo e o tier da força no
  máximo (como arremesso). A raridade da forja agora soma no dano do arco (antes não somava).
- **Cajado do Mago e Grande Cajado** (`MagesStaff.strTier`): pancada cresce com a força (Grande Cajado parte do tier 4).
- **Arco como arma principal** a partir do nível 13 (`SpiritBow.MAIN_LEVEL`): equipa na mão; tocar no inimigo atira (`Hero.handle`).
- Teste de dano (`JAMES_VITRINE=dano`): força 10/18/26, compara com armas achadas, pega os 2 andares
  mais fundos do caminho e mede uma vez por andar. O Anão Blindado (veio do mod More Mobs) tem dano de -10 a 30;
  no combate o negativo vira 0.

## Preferências do James
- Nada de herói que não toma dano e mata com 1 golpe.
- Gosta de **muitos Pergaminhos de Melhoria** (várias builds): **não cortar**.
- **Talentos com escolha** (24/12, troca o pedido de 12/12 de liberar todos): 1 ponto por nível, no máximo 50
  (`Hero.MAX_TALENT_POINTS`), mais 3 por fora com o Pergaminho dos Três Mestres (`Masters`). Os talentos pedem 67 a 73.
- A **força do herói deve influenciar** o dano das armas; arma inicial não pode ficar para trás (16/12).
- O jogo tem **mais de 100 andares** (137 no caminho): a escala tem que funcionar até o fim.

## Partida registrada (16/12)
- `JAMES_VITRINE=partida` (`Partida.java` + `Jogador.java` + `Bancada.java`): os 12 personagens jogam do andar 1 ao
  137, 3 partidas cada, em dois modos: **só golpe** e **jogador** (pega os itens sorteados de cada andar, troca de
  arma/armadura levando as melhorias como o ferreiro, usa 2 anéis, até 3 varinhas, arremesso, Poção de Cura e
  descanso). Combate de verdade (`Char.attack`), Modo James desligado, sem golpe surpresa.
  Saída no branch `relatorio`: `PARTIDA`/`ACHADO` no relatório, `partida.csv` (andar a andar, com a build) e
  `numeros.csv` (bancada: toda arma, armadura, arremesso e varinha em +0/+5/+10, dano por turno e com força 18).
  Ainda sem poderes, aliados e golpes especiais dos chefes (Tengu, DM-300 e Rei Anão só funcionam na sala deles).
- Resultado (jogador): até o 104 quase ninguém morre; do 105 em diante é muro para todos (19 a 75 mortes por
  partida). Melhores: Invocador 20, Arqueiro 23, Lutador 34. Piores: Duelista 82, Ladino 80, Clérigo 72.
- Achados: a Manopla de Pedra (stone gauntlet) é a arma final em 19 de 36 partidas; as armas próprias são largadas
  (só Lutador e Clérigo ficam com a delas); todos terminam com armadura de placas. Na bancada, a Maça do Clérigo com
  força 18 é a arma que mais bate no jogo. Elemental começa com a Espada Curta Gasta. Andares 59–77 e 85–98 quase não
  dão XP. Sobram pontos de talento no nível 50. Chefes novos quase não machucam com o golpe comum.
  Arquivos em `/mnt/project-files/partida/`.

## Jogador de testes de verdade (17/12)
- `Explorador.java` (`JAMES_VITRINE=jogador`, `JAMES_CLASSE=FIGHTER`..., `JAMES_TEMPO` minutos): joga o jogo real,
  sem trapaça: explora o mapa, luta (arma, varinhas, arremesso), pega itens, come, bebe força/experiência/cura, lê
  melhorias, troca arma/armadura/anel, gasta talentos (subclasse no 12, habilidade no 18), desce pela escada do
  caminho principal. Morrer não para: Ankh abençoado revive e a morte fica registrada com a causa.
- Grava `jogador_<classe>.csv` (andar, nível, turnos, mortos, dano dado/tomado, mortes, itens, ouro, build, eventos).
- `jogador.yml`: todos em paralelo (só pelo botão), junta em `tools/jogador_resumo.py`
  e guarda no branch `jogador-resultados` (pasta `ultimo/`).
- 17/12 aprendeu: comprar e vender (WndShop.shop), missões dos povoados (viaja até o povoado e volta),
  Runa de Teleporte, ir atrás do chefe, bancada (desmonta e forja), poderes do livro, poções de arremesso,
  pergaminhos de fuga/luta, Mapeamento, Remover Maldição, artefato, larga itens com a mochila cheia.
  Quando falta comida ganha uma ração e anota (coluna sem_comida). Desiste do andar após 12 mortes nele.
- Ainda não faz: alquimia, sementes, bombas, comandar aliados.
- Conferência rápida: `jogador.yml` fora do main grava em `conferencia/` (não mexe no `ultimo/`).
- Primeiros testes (Lutador, 20 min): chega ao andar ~100–117; morre muito com Slime no começo e por fome.

## Andares 11 a 137 (25/12, crítica com números; em branch, esperando a publicação única do James)
- **Problema medido** (rodada 899, 11 personagens, 137 andares): 61% das lutas do andar 11 em diante não davam
  experiência (86% do 53 ao 78) e metade também não deixava item, porque o limite de nível do inimigo ficava para
  trás. E o custo de vencer um inimigo comum (parte da vida que um herói cuidadoso perde) ia de 13% no 53 ao 78
  para 28% no 79 ao 105 e 271% do 106 em diante; no Shattered original vai de 4% a 14%.
- **Experiência** (`Scaling.exp`): do andar 11 em diante cada inimigo comum vale uma parte do nível, para dar um nível a
  cada 3 andares (24 no 52, 33 no 78, 50 no 130). Quem está na frente ganha 25% menos por nível de vantagem; quem
  está atrás ganha mais, até o triplo. Nunca zero. Chefes e o começo (até o 10) ficam como no Shattered.
- **Itens**: o inimigo só para de deixar itens para quem passou 8 níveis do esperado no andar.
- **Freio no fim**: crescimento cheio até o 50º andar extra e um terço depois (no 137: vida x3,5, dano x2,4, acerto x1,8;
  antes x4,85, x3,2 e x2,3).
- **Inimigos que vieram de mods** (`assets/mobs/*.json`) fora da faixa da região deles foram trazidos para ela: Goblin,
  Tarântula, Brigão, Anão Ancião, Anão Blindado, Guarda de Pukhraj, Mímico das Trevas, Tentáculo, Desconhecido, Olho Branco,
  Tanque, Soldado e Pesquisador. O Mímico acertava sempre (250 de acerto) e batia 35 a 65.
- **Resultado na conta**: 13% → 8% (53 ao 78), 28% → 15% (79 ao 105), 271% → 29% (106 ao 137). Continua a subir, sem muro.
- **Magia dos inimigos** não cresce por andar de propósito (ela ignora armadura), mas agora acompanha o Difícil e o
  Pesadelo (`Scaling.magic`); antes só o golpe acompanhava.
- **Medir um trecho**: `JAMES_TRECHO=53-78 JAMES_SEMENTE=1` na vitrine `jogador` (o botão do `jogador.yml` também tem os
  dois campos): herói já crescido, mesmos mapas para a mesma semente. Serve para comparar antes e depois.
- Até a rodada 899 o robô pulava os andares de mini chefe 7, 12, 17, 22, 32, 37, 42 e 47 (não pisava na porta da arena).

## Falta
- Andares 11 a 52 ficaram mais fáceis que o Shattered (1% a 4% da vida por inimigo, contra 4% a 6%): decidir com o James.
- Talentos das faixas 5 e 6: o Espectral e o Guerreiro têm um próprio em cada (27/12, piloto); os outros 9 ainda são iguais.
  Duelo no nível 50, com 3 pontos em cada (40 lutas por jeito): Espectral na build de ataque foi de 84 para 110 de dano por turno (+32%); Guerreiro
  equilibrado ficou igual (74). A Muralha e o Último de Pé ajudam a aguentar, e o duelo não mede o Último de Pé, porque lá ninguém morre.

## Comida e jogador de testes completo (18/12)
- Por que faltava comida: o herói gasta ~600 de fome por andar (mediana 375) e cada andar dava 1 comida (300);
  lojas fixas só até o andar ~21. Agora metade dos andares traz mais uma comida e o mercador viajante vende 2
  rações (Level.create, Merchant.fill). Falta caiu ~25% no teste; o resto vem de andares com muitas mortes.
- Jogador de testes agora: abre portas trancadas (o laboratório do caldeirão fica atrás de uma), pisa no capim
  para achar sementes, enxerga o que está nas bolsas (antes ignorava poções, pergaminhos, sementes e varinhas
  guardadas), faz alquimia (fruta, carne cozida; poção de 3 sementes ainda rara) e sai da tela de alquimia.
- O resumo mostra `portas=`, `sementes=`, `sem_tempo={...}` (o que tentava quando a ação não gastou tempo) e
  eventos `lento:` / `PRESO FORA DO JOGO` (onde o jogo ficou preso). O jogador.yml joga de novo quando a
  textura não carrega.
- Achado: fechamento do jogo em Dungeon.findPath (vis nulo na troca de andar), corrigido.

## Personagens parelhos (24/12, publicado com o ok do James)
- Pedido do James: "deixar o mais equilibrado possível para não ter uma preferência maior pelo mais forte".
- **Medida**: vitrine `equilibrio` (`testes/Duelo.java`): os 11 lutam 15 turnos de verdade contra 1 e 3 inimigos, nos
  níveis 13, 30 e 50, com o equipamento que o robô costuma ter. Soma golpe, poder, fogo e aliados. Sem talentos.
  `JAMES_VEZES` = repetições, `JAMES_DUELO=0/4` = um quarto (4 em paralelo levam cerca de 2 minutos no PC).
  Não mede defesa, invisibilidade do Ladino, campeã e monge da Duelista, assassino e corredor do
  Ladino, sacerdote do Clérigo nem habilidades de armadura.
- **Régua**: o Clérigo (Paladino), que não muda.
- **Desceram**: Invocador na subclasse Necromante (até 3 aliados somando esqueletos, Cavaleiro,
  cópia e companheiro do Sino; dano menor dos três e do companheiro do Sino), Lutador (poderes metade do soco, luvas +2,
  Aura +25%), Besteiro (tiros de poder 55%), estilingue (x2 e +0,1), Lâmina do Espectral (x1,5), Muro de Fogo (metade).
- **Subiram**: Mago e Ladino +3% por nível (Duelista também, só no golpe comum, desde 26/12), Guerreiro +2%, Caçadora +1% e Tiro Espiritual triplo.
- O bônus de talentos entrava duas vezes nos tiros do Besteiro e no Contra-Ataque; agora entra uma vez.
- Os números ficam em `ClassEdge.java`.
- **Régua nova (24/12, James: "use as métricas do jogo original")**: Shattered v2.1.0, commit 6067d21d do histórico do repo.
  Com talentos (`JAMES_BUILD=ataque` ou `equilibrada`, `testes/Builds.java`), no nível 30, o mais forte do original bate 43
  por turno. Antes do ajuste: Invocador 102, Espectral 81, Lutador 75, Besteiro 74, Caçadora 57, os outros 42 a 47. Depois: 41 a 53.
- **Dano recebido** (`ClassEdge.taken`): `JAMES_DEFESA=1` mede. No original ninguém recebe mais ou menos por classe; é regra do James.

## Tiro comum do arco e da besta (24/12)
- James: "muitas vezes não dão dano nenhum". Causa: a armadura do inimigo segurava o tiro todo (regra do Shattered). No nível 4,
  30% dos acertos no Esqueleto davam 0; no 30, 46% no Anão Armado.
- Agora (`SpiritBow.pierce` e `growth`): pelo menos metade do tiro sempre passa, e o dano ganha +2 desde o começo e +1 a cada
  10 níveis, só no tiro (os poderes do Besteiro ficam como estavam). James quer que cresça o jogo todo, porque o arco e a besta não são a arma principal.
- Conferência: vitrine `tiro` (`testes/ShotCheck`), falha se algum acerto der 0.

## Especiais (24/12, `ClassSpecial`)
- Medidos na vitrine `equilibrio` (nível 30, talentos de ataque, 8 lutas de cada, com e sem o especial; `JAMES_ESPECIAL=0`
  desliga e `JAMES_NIVEL=30` mede só esse nível). Contra 1 inimigo o especial soma de 0 a 5 de dano por turno e o jeito
  mais forte de cada um fica entre 48 e 55: Lutador 53, Besteiro 48, Espectral 49, Druida 55.
- Guerreiro, Ladino e Invocador não entram nessa conta: o especial deles some na subclasse (nível 12).

## Antes e depois do ajuste de 25/12 (robô, jogo inteiro, uma partida por personagem)
- Crítica completa para o James: https://claude.ai/artifact/M7TNt6wfdrqvTpLJgYogjB
- Sem contar mini chefes. Versão 899 e depois o ajuste (commit cf87848ed, antes do conserto dos mods, da Máscara e do mercador):

| Andares | Andares com 5+ mortos e zero XP | Mortes por andar | Itens por andar |
| --- | --- | --- | --- |
| 2 a 10 | 2% e 0% | 3,4 e 2,3 | 7,8 e 8,9 |
| 11 a 27 | 19% e 0% | 0,8 e 0,9 | 6,0 e 6,3 |
| 28 a 52 | 34% e 0% | 1,8 e 2,3 | 5,8 e 6,7 |
| 53 a 78 | 44% e 0% | 3,9 e 3,1 | 4,0 e 4,5 |
| 79 a 105 | 34% e 2% | 6,7 e 5,0 | 2,8 e 3,6 |
| 106 a 137 | 14% e 9% | 9,7 e 8,3 | 1,1 e 2,3 |

- O robô não sabe vencer a Fera Ratazana (andar 7, só sente dano comendo a isca): morre 12 vezes e pula o andar.
- Falta o James decidir: andares 11 a 52 mais fáceis que o Shattered.

## Trecho 50 a 80 na versão 919 (26/12, robô, 32 pares de partidas com o mesmo herói e a mesma semente)
- Pedido do James: "um teste só com esses andares, dos 50 ao 80, para ver se deu certo". Regra da 899 e regra da 919 no mesmo jogo.
- Experiência: andares com 5+ mortos e zero XP caíram de 338 em 783 (43%) para 1 em 793, e esse é de chefe (52).
- Mortes por andar: 4,4 e 4,2, igual dentro da sorte. Do 53 ao 64: 4,1 e 4,2. Do 73 ao 78: 6,4 e 5,1, melhora de verdade.
- O freio dos inimigos só começa perto do andar 65; por isso o 53 ao 64 não mudou. A rodada de 25/12 (3,9 e 3,1) era uma partida só.
- Nível no fim: 34 e 35. Itens por andar: 4,7 e 5,1. O Besteiro chegou ao 80 nas três partidas.
- Resultados: branch `jogador-resultados`, `conferencias/antes_depois_51882555889`.

## Ajuste do andar 53 ao 70 (26/12, no branch, ainda não publicado)
- Pedido do James: melhorar a dificuldade por trechos, uma conversa por trecho (50 ao 70, 71 ao 100, 101 ao 137). Meta sugerida,
  que ele não confirmou número por número: 2 mortes do robô por andar até o 52 e 3 do 53 em diante, sem contar chefes.
- Tabela `EASE` no `Scaling.java` (andar, vida, dano): {52, 1, 1}, {54, .96, .92}, {70, .91, .82}. Emenda com o 71 ao 100, que
  começa em {71, .90, .80}.
- Medido com o robô que atira (10 personagens, 3 mapas): 3,8 mortes por andar e, com o ajuste, 3,0. Um alívio com o dobro da força
  deu 2,8. O ajuste medido terminava em {70, .92, .84}; os números finais são um fio mais leves, para emendar com o 71.
- Continuam acima da meta: Druida 5,3, Duelista perto de 5, Clérigo e Caçadora 4,7. Espectral, Invocador e Lutador ficam abaixo de 1.
- Medições anteriores com arco, besta e estilingue exageram as mortes: até 26/12 o robô não atirava.
- `MovieClip.java`: quadro lento contava o fim do golpe duas vezes e fechava o jogo com a Duelista (9 partidas de 9; com o conserto, 0 de 3).

## Trecho 71 a 100 (26/12, em branch, esperando a junção dos três trechos e o ok do James)
- Tabela `EASE` do `Scaling.java` (andar, vida, dano dos inimigos): 71 a 78 em 0,90 e 0,80; 79 a 84 em 0,83 e 0,66; 85 a 90 em 0,76 e
  0,54 (bruxos e elementais, o pedaço mais difícil); 91 em 0,82 e 0,65 até 100 em 0,84 e 0,68.
- Mortes do robô por andar, com o robô consertado (antes: 30 partidas; depois: 22 partidas em outros mapas): 71 a 78 de 4,7 para 3,2
  (meta 3); 79 a 100 de 7,2 para 4,3 (meta 4). A meta é sugestão do coordenador, James não confirmou número por número.
- **DM-300 (78) não é forte demais**: o robô batia nele invulnerável, sem derrubar a torre. Ensinado, venceu 19 de 19. Em parte das
  partidas o 78 é o Dragão das Profundezas (`Bosses.regionAlt`), mais duro para quem luta de perto.
- **O robô agora** derruba a torre, sai das casas marcadas, procura o chefe que sumiu da vista, atira com arco, besta e estilingue e usa a
  habilidade da Duelista. Medidas de antes de 26/12 exageram as mortes de Caçadora, Besteiro, Druida e Duelista.
- **Duelista continua a que mais morre** no trecho (10 por andar; o segundo, o Clérigo, 7; Lutador e Espectral, menos de 1). Falta saber se
  é o robô (só usa a habilidade do florete) ou se ela é fraca do 71 em diante.
- Conserto do jogo: `MovieClip.updateAnimation` avisava o fim da animação duas vezes num quadro lento; a habilidade da Duelista batia de
  novo no alvo anterior e podia fechar o jogo.
- `jogador.yml` e `tools/alivio.py` deste branch são só para medir: não vão ao main. Resultados: `conferencias/regras_51961597379` e
  `regras_51969366073` no branch `jogador-resultados`.

## Trecho 101 a 137 (26/12, em branch, esperando a junção dos três trechos e o ok do James)
- **Do 106 em diante a tabela mudou depois**, com o robô corrigido: vale a seção "106 ao final, medido de novo", no fim deste arquivo.
- Tabela `EASE` do `Scaling.java` (andar, vida, dano dos inimigos): do 100 em 0,84 e 0,68 até o 105 em 0,80 e 0,62; 106 a 113 em 0,55 e
  0,36; 118 em 0,69 e 0,51, subindo até o 137 em 0,73 e 0,55. O degrau no 106 existe porque ali entram os inimigos da última região, bem
  mais fortes de base, em cima do crescimento por andar.
- Mortes do robô por andar, com o mesmo robô (antes: 22 partidas, sementes 1 e 2; depois: 33 partidas, sementes 3, 4 e 6): 101 a 104 de 7,4
  para 3,9; 106 a 115 de 10,3 para 4,6; 116 a 125 de 10,1 para 4,7; 126 a 135 de 10,2 para 5,4. Meta sugerida pelo coordenador, que o James
  não confirmou número por número: 4 e 5. O robô desiste do andar com 12 mortes, então o "antes" é ainda pior do que parece.
- Experiência: nenhum andar comum com 5 ou mais mortos ficou sem experiência (0 de 541, sem contar quem já está no nível 50).
- **Chefes**: 105 com 4,9 mortes (era 6,2). No 136 (Yog) o robô perde quase sempre (11,3), com qualquer alívio: nem com metade da vida e 30%
  do dano saiu do lugar (8,4). Falta saber se é o robô, que não sabe a luta, ou se o chefe é duro demais.
- **Personagens ainda longe um do outro** (106 a 135): Invocador 0,9, Espectral 1,8, Mago 2,4, Caçadora 2,8, Clérigo 3,8, Lutador 4,5,
  Guerreiro 4,9, Besteiro 7,4, Ladino 7,9, Druida 8,3, Duelista 9,0. A tabela mexe no andar, não no personagem. São 3 partidas de cada.
- O robô agora acende a tocha nos andares escuros (do 106 em diante morria para quem não via) e anda quando uma quina bloqueia o tiro.
- `jogador.yml` e as ferramentas de lote vêm do branch kx4joj (robô rápido).

## Junção dos três trechos (26/12, branch claude/project-thread-74nl7o, esperando o teste do jogo inteiro e o ok do James)
- A branch tem os três ajustes, o conserto da queda nos andares de mini chefe, o conserto da animação e o robô rápido.
- Medir um trecho aqui: `bash tools/jogar_lote.sh SAIDA 101-137 todas "7 8 9"`. James pediu o teste do jogo inteiro dividido em várias conversas.

## Teste do 106 ao 137 e a luta do Yog (26/12, na mesma branch, esperando o ok do James)
- 33 partidas em mapas novos (sementes 7, 8 e 9): nenhuma fechou nem travou, 5,0 mortes por andar (meta 5), 1 de 436 andares sem
  experiência. Destoam: Espectral 0,4, Invocador 1,4, Clérigo 8,9 e Duelista 8,5.
- **Yog (136)**: as fases usavam números fixos do Shattered (300 por fase, fase final com 100). Com 2511 de vida, a fase final começava com
  1611. Agora são partes da vida total (`YogDzewa.share`), e ela começa com 251.
- **O que mais pesava era o robô**, que batia no punho protegido. Agora ele leva o punho para mais de 4 casas do Yog, espera fora da mira e
  acha o chefe no escuro. Lutas que começam no 136: 0 de 33 para 16 de 33 vitórias só com o robô, e 18 de 33 com as fases certas (essa
  diferença pequena pode ser sorte). Vindo do 126 a pé, 7 de 22 (antes 0 de 33): ali o robô deixa ninhos de demônio vivos, e, como no
  Shattered, cada ninho vivo troca uma larva do Yog por um demônio estripador, que é quem mais mata nessa luta. O chefe é vencível.
- Outros chefes: só o **Rei dos Anões** (105) tinha o mesmo defeito, consertado (ver a conferência do 79 ao 105). Goo,
  Tengu, DM-300, Guardiã e os chefes de `james/boss` já usam fração da vida.

## Trecho 1 a 27 na junção (26/12, em branch, esperando o ok do James)
- **Mudança no jogo**: a Besta Tóxica e o Caranguejo Couraçado só aparecem do 3º andar da masmorra em diante (`NewMobs.CRAB_DEPTH`). São
  caranguejos do Shattered, que lá só vêm no 3º. O coordenador mandou seguir; o James ainda não aprovou.
- **Efeito, medido nos dois primeiros andares da masmorra** (88 partidas de cada lado, mesmo robô): 2,28 para 1,29 mortes por andar
  (erro 0,25 e 0,16). No 1º andar, de 1,7 para 0,65. Nas 33 partidas do 1 ao 27 o efeito some no meio da sorte (0,92 e 0,85 do 2 ao 10).
- **O robô é que exagerava o começo**: com o jogo igual, só consertar o robô baixou o 2 ao 10 de 3,2 para 0,9 e o 11 ao 26 de 0,6 para 0,15.
  Agora ele, ao morrer, recomeça na entrada do andar com a vida cheia e não volta ao item que o matou (`JAMES_RENASCE=perto` traz o jeito
  antigo; em arena fechada fica no lugar, só com a vida cheia); joga a isca da Fera Ratazana (andar 7: de 26 partidas com 12 mortes para
  nenhuma); atira com o cajado e chama o companheiro do Sino.
- **Por isso os números do 50 em diante, medidos com o robô antigo, não se comparam com estes** e precisam ser medidos de novo.
- **Invocador não é fraco**: o robô nunca atirava com o cajado (o Mago também não) nem chamava o companheiro. Agora 0,7 por andar do 2 ao 10,
  abaixo da média. Entre os 11, vai de 0,25 (Espectral) a 1,5 (Clérigo e Duelista); com 3 partidas de cada, só a sorte já explica boa parte.
- Com a mudança, 33 partidas: 2 a 10 com 0,85 (erro 0,13), 11 a 26 com 0,23, sem contar mini chefes. Experiência em todo andar, nível 15 a 18 no
  fim do 27, nenhuma queda. O que mais mata no começo: gás de armadilha, espectros, enxame de moscas e piranhas.
- O robô não faz a história do amuleto falso no 27: vence o chefe e "pula".
- O aviso "waited more than 10 seconds on levelgen" aparece em toda troca de andar no robô rápido e é falso: o relógio do jogo corre acelerado.

## Teste do 28 ao 52 na junção (26/12, 33 partidas do robô rápido, sementes 7, 8 e 9, commit 7411d10; só medição)
- As 33 partidas terminaram, sem travar nem fechar. O aviso "10 seconds on levelgen" no relatório é o relógio acelerado do robô.
- Mortes por andar: 2,9 (erro 0,4); sem os andares de chefe (32, 37, 42, 47 e 52), 2,6. Meta sugerida, que o James não confirmou: 2.
  Esses andares não mudaram com a tabela `EASE`. Quase metade dos andares passa sem morte; em 106 de 825 o robô chegou a 12.
- **Destoam**: Caçadora 7,2 e Duelista 6,2. Sem as duas a média é 2,0. Druida 3,4, Ladino 3,4, Besteiro 3,0, Mago 3,0, Clérigo 2,3,
  Guerreiro 2,2, Invocador 0,4, Espectral 0,4, Lutador 0,1. São 3 partidas de cada.
- **Chefes**: 37 (Lich) 7,6, com 12 mortes em 19 das 33 partidas, quase sempre para os espectros; 42 (Lorde Demônio) 5,9; 47 4,1; 32 1,9.
  Não se sabe quanto disso é o robô, que renasce no meio dos espectros.
- 52 (Tengu) deu 1,2, mas 10 das 33 partidas pularam o andar: o robô só procura chefe sumido nas arenas novas (`boss()` no
  `Explorador.java`), não na do Tengu. O número é mais baixo do que devia.
- Experiência: nenhum dos 759 andares com 5 ou mais mortos ficou em zero. Nível 25 a 28 no 52, parecido entre os 11.
- Tudo andar a andar: `/mnt/project-files/jogador/trecho_28-52_26-12/partidas.csv`.
- **Caçadora: era o robô** (26/12). Ele nunca usava o Tiro Espiritual, o especial dela a cada 5 flechas certas. Ensinado (`huntressAction` no
  `Explorador.java`), ela foi de 7,2 para 4,7 nos mesmos 6 mapas e deu 3,6 em 8 mapas novos; juntando os 14, 4,1 mortes por andar. O dano que ela
  leva por inimigo morto caiu pela metade. O Besteiro, com o mesmo robô nos 8 mapas novos, deu 4,1: os dois arqueiros ficam iguais.
  Nada mudou no jogo. Medidas da Caçadora de antes disso, em qualquer trecho, exageram as mortes.
- Os dois arqueiros ainda ficam acima da média (2,9). A Caçadora morre mais no começo do trecho (29 ao 36, perto de 6) e pouco do 43 em diante,
  fora o 47. O robô não recua, não usa a armadilha do Besteiro nem marca o inimigo com arremesso, e a dose disso não foi medida.
- Testado e sem ganho claro na Caçadora: arremessar para ganhar a Marca do Atirador (4,4) e bater de perto com a arma da mão (4,2).

### Repetido com o robô corrigido por todas as conversas (commit d9e4e0c, 66 partidas, sementes 7 a 12)
- Mortes por andar: 1,2 (erro 0,1); 0,9 sem os andares de chefe. Nas mesmas 33 partidas de antes: de 2,9 para 1,0. Meta sugerida: 2.
- Duelista 2,8 (erro 0,8; um mapa só deu 6,7), Besteiro 1,9, Druida 1,8, Ladino 1,5, Caçadora 1,4, Clérigo 1,1, Mago 0,9, Guerreiro 0,8,
  Espectral 0,4, Lutador 0,2, Invocador 0,2.
- Chefes: 37 (Lich) 5,6 e continua o pico; 47 2,7; 42 1,9 (era 5,9); 32 0,6; 52 (Tengu) 0,3.
- **Tengu enfrentado e vencido em 53 das 66 partidas**; em 12 o robô desistiu da sala e em 1 o jogo fechou.
- **Queda consertada** (`PrisonBossLevel`): na sala do Tengu, apagar as armadilhas que somem tirava itens da lista enquanto ela era percorrida.
  A pilha e o código mostram a causa, mas a queda não se repetiu em 42 lutas sem o conserto; com ele, 42 lutas sem queda.
- Experiência: nenhum dos 1538 andares com 5 ou mais mortos ficou em zero. Nível 25 a 29 no 52.
- Faltou comida 22 vezes por partida (era 7,5 com o robô antigo). Não se sabe por quê; olhar antes de concluir algo sobre comida.
- Tudo andar a andar: `/mnt/project-files/jogador/trecho_28-52_26-12/partidas_robo_corrigido.csv`.

## Conferência do 79 ao 105 com os três trechos juntos (26/12, branch claude/project-thread-4u8iwn, sem publicar)
- 33 partidas (sementes 7, 8 e 9), todas terminaram, nenhuma travou. Mortes por andar: 3,9 (79 a 84 4,2; 85 a 90 4,2; 91 a 95 3,9; 96 a 100
  3,2; 101 a 105 3,6). A passagem do 100 para o 101 não tem degrau (2,2 e 3,2). Medido com o robô antigo, que recomeçava o andar em
  desvantagem: refazer com o robô junto.
- **Rei dos Anões (105) era impossível**: as levas de súditos esperavam o escudo cair a 200 e 100, números do Shattered para 300 de vida. Aqui ele
  tem 755, o escudo parava em 507 e a luta não acabava, com a sala trancada. `DwarfKing.java`: levas em 2/3 e 1/3 da vida, fase final em 1/6 e
  dano por súdito arredondado para cima. Com 300 (ou 450 no desafio) fica igual ao Shattered. O robô foi de 0 vitórias em 23 lutas para 14 em 21.
  Metade das partidas tem a Máquina de Guerra no lugar dele.
- **Duelista**: 10 mortes por andar em 8 mapas; o Ladino, 4,7. Testes numa cópia: sem a habilidade do florete, igual; com uma segunda arma tão melhorada quanto a
  primeira, 7,5; com +2% ou +3% de dano por nível (o que Guerreiro e Ladino têm no `ClassEdge.percentPerLevel` e ela não), 6,1. O Ladino sem
  o bônus dele vai de 4,7 para 10,2. Ou seja: ela é fraca por falta do bônus, não só mal jogada. Resolvido mais abaixo, com o robô corrigido. A régua do nível 30 (`Duelo.java`) usa a habilidade com a carga cheia, por isso ela parecia igual às outras.
- O robô agora entra no salão do Rei, luta com os súditos enquanto ele está no trono e volta para pegar a engrenagem da Máquina de Guerra.

## 106 ao final, medido de novo com o robô corrigido (26/12, branch claude/project-thread-74nl7o, esperando o ok do James)
- O alívio escolhido com o robô antigo ficou forte demais: 2,6 mortes por andar (33 partidas), contra a meta sugerida de 5.
- Tabela `EASE` nova: 106 a 113 em 0,68 de vida e 0,50 de dano; 118 em 0,82 e 0,66; 137 em 0,88 e 0,73. O 100 e o 105 não mudaram.
- Em 33 partidas de mapas novos (sementes 11, 12 e 13), nenhuma fechou nem travou: 5,3 (106 a 115), 4,9 (116 a 125) e 5,2 (126 a 135); média 5,1.
  Sem alívio nenhum seriam 8,5 (22 partidas), então o muro existia mesmo com o robô bom. 1 de 375 andares sem experiência.
- **Yog (136)** é o pico: 6,5 mortes, e o robô vence 17 de 33.
- Por personagem: Invocador 0,1, Caçadora 2,9, Espectral 3,1, Mago 4,1, Guerreiro 4,3, Lutador 4,4, Ladino 6,2, Besteiro 6,8, Clérigo 7,0, Druida 7,4,
  Duelista 10,2. São 3 partidas de cada; Invocador (fácil) e Duelista (difícil) destoam em todas as medições.

## Teste final do andar 53 ao 78, com os três trechos juntos (26/12, commit 7411d1095)
- 66 partidas do robô rápido (11 personagens, sementes 7 a 12): todas até o fim, sem queda nem trava.
- Mortes por andar, sem chefes: 3,1 (meta 3). Do 53 ao 70, 3,2; do 71 ao 77, 2,7. Sem salto do 70 (2,4) para o 71 (2,5).
- Zero XP: 0 de 1.482 andares com 5+ mortos. Nível 24 no começo e 35 no fim.
- (robô antigo) Destoam: Duelista 6,7 (chefes 8,4); Invocador 0,2; Espectral 0,4; Lutador 1,3. Os outros, de 2,8 a 4,4.
- O salto maior é do 53 (1,0) para o 54 (5,3), e depois assenta perto de 4.
- "waited more than 10 seconds on levelgen" no log é do robô rápido: o relógio dele corre mais que o tempo real.

## Andar 53 ao 78 de novo, com o robô corrigido (26/12, esperando o ok do James)
- Os números acima, do robô antigo, exageravam. Com o corrigido (33 partidas por linha, sem chefes, mortes por andar):
  com o alívio antigo 1,3; sem alívio nenhum (a regra publicada) 1,9; com a tabela nova 1,8, em mapas novos.
- **O alívio saiu**: era preciso só pela conta do robô antigo. Ficou só uma entrada mais suave: {53, 1, 1}, {54, .96, .90}, {60, 1, 1},
  {78, 1, 1}. O 79 em diante é do outro trecho, e o pulo da tabela do 78 (1) para o 79 (.83 e .66) precisa ser revisto com ele.
- A meta 3 foi pensada na conta do robô antigo. Para chegar a 3 com o corrigido seria preciso endurecer além do jogo publicado; não foi feito.
- Vindo a pé do 48 (33 partidas, sem alívio): 48 a 53 perto de 0,7; 54 a 57 perto de 2,1; 60 em 0,7. O salto está no 54, onde as cavernas
  começam de verdade (o 53 é 0,5). Com a entrada suave o 54 ao 57 deu 2,4 em outros mapas: o efeito não aparece no meio da sorte.
- Destoam: Duelista 3,3; Invocador 0,3; Lutador 0,9; Espectral 0,9. Os outros, de 1,6 a 2,5.
- **Trava rara do Besteiro, consertada (26/12)**: o tiro especial empurrava um inimigo que tinha morrido ou sumido no mesmo tiro (`ArcaneBow.afterShot`
  chama `Fists.push`), e o `effects/Pushing` esperava para sempre a animação de quem já não tinha figura. Agora ele passa a vez. Vale para os 24 lugares que
  empurram. Com a maldição "prodigiosa" forçada na besta, 8 partidas do 53 ao 90 pararam 45 vezes antes e nenhuma depois.

## 79 ao 105 de novo, com o robô corrigido (26/12, branch claude/project-thread-4u8iwn, esperando o ok do James para publicar)
- O alívio escolhido com o robô antigo ficou forte demais: 1,7 morte por andar (44 partidas), contra a meta sugerida de 4.
- Tabela `EASE` nova: {78, 1, 1}, {81, .92, .84}, {90, .92, .84}, {96, 1, 1}, {105, 1, 1}. Em 33 partidas de mapas novos (sementes 11, 12 e 13), nenhuma
  fechou nem travou: 3,9 (79 a 84 3,7; 85 a 90 4,0; 91 a 95 4,3; 96 a 100 3,6; 101 a 105 3,8). 1 de 776 andares com 5+ mortos sem experiência.
- Sem alívio nenhum: 4,6 (33 partidas, ainda com a Duelista fraca), com o pico do 85 ao 90 em 5,6.
- O 79 (4,5) é mais duro que o 53 ao 78 (1,8) mesmo com a tabela lisa: ali começam os inimigos da cidade dos anões. É assim também no jogo publicado.
- **Duelista: +3% de dano por nível só no golpe comum** (James escolheu no cartão, 26/12). Em 8 mapas: 5,8 mortes por andar sem o bônus, 2,0
  assim e 1,6 com o bônus em tudo. Na régua do `Duelo.java` (nível 30, sem talentos, 1 inimigo): 38 sem, 46 assim, 75 com o bônus em tudo; Ladino 41, Guerreiro 38.
  Por isso a habilidade fica de fora (`ClassEdge.damage` olha `abilityWeapon`).
- **O robô deixava a Duelista sem arma**: ao equipar, a Campeã pergunta em qual mão, e o robô fechava a janela. Depois de uma armadilha de desarmar ela
  lutava de mãos vazias até o fim. Medidas dela de antes disso, em qualquer trecho, exageram as mortes.
- Quedas consertadas: `DwarfKing.KingDamager` percorria a lista de inimigos enquanto ela mudava (1 partida em 66); `Flail.accuracyFactor` sem alvo (1 vez).
  Nenhuma das duas foi repetida de propósito: a pilha do erro mostra a causa.

## Mais difícil do 28 ao 78 e um andar puxado a cada 5 (26/12, sem publicar, esperando o ok do James)
- Pedido do James: não quer o jogo muito fácil, quem joga desatento deve morrer, e a cada 4 ou 5 andares um deve ser mais difícil.
  **Vence os textos acima sobre alívio e sobre não passar do jogo publicado.**
- **Andar puxado** (`HardFloors`): um andar comum no meio do caminho entre dois chefes ou mini chefes, do 10 em diante. Força toda do 28 em
  diante: vida +12%, dano +25%, inimigos +25%; no 10, metade. Aviso na entrada. A posição muda um pouco com a partida, como a dos mini chefes.
- **Tabela EASE**: {27, 1, 1}, {30, 1.15, 1.45}, {52, 1.2, 1.6}, {54, 1.15, 1.5}, {60, 1.2, 1.6}, {78, 1.25, 1.85}, {79, .97, .95}. Em andar de
  chefe e de mini chefe só vale metade do que passa de 1, e no do Lich (37) nada, porque ele já era o pico.
- Mortes do robô por andar comum: 28 ao 51 de 0,65 (22 partidas) para 1,95 (33, mapas novos); 53 ao 77 de 1,1 para 3,0. Puxados: 2,8 contra 1,7
  dos outros no primeiro trecho e 4,2 contra 2,6 no segundo. Passagem do 78 para o 79 sem salto (77: 4,5; 79: 2,4; 80: 3,7; 22 partidas).
- Justiça: em 68 mil golpes diretos, nenhum tirou a vida inteira de uma vez; 1 em cada 100 tira 25% (28 ao 52) ou 46% (53 ao 78).
  Um nível acima (dano 2,1 no 78) já dava golpe de vida cheia e foi recusado. Magia e gás não entraram nessa conta.
- Destoam no 53 ao 77: Besteiro 4,9 e Druida 4,5 acima; Invocador 1,1, Espectral 1,1 e Lutador 2,2 abaixo.
- Falta: medir o jogo inteiro com os puxados, principalmente do 79 em diante, onde o robô já morria de 4 a 5 vezes por andar.

## 106 ao final com os andares puxados (26/12, 33 partidas, sementes 7, 8 e 9, versão 1c063bf, sem publicar)
- 5,3 mortes por andar (antes dos puxados 5,1, em outros mapas): 106 a 115 5,3; 116 a 125 5,0; 126 a 135 5,5. Dentro da meta sugerida, **tabela não mudou**. Nenhuma fechou nem travou.
- Puxados (108, 114, 119, 124, 129 e 134): 7,9; os outros andares, 4,7.
- **O robô desiste de um andar na 12ª morte**, então essas médias são um piso. Ele desistiu de 91 dos 198 andares puxados e de 171 dos 792 comuns
  (nos dois juntos 26%, igual à medição sem os puxados). Se os puxados parecerem demais do 106 em diante, o ajuste é a força em `HardFloors.part`.
- Por personagem: Ladino 8,7; Besteiro 8,1; Duelista 7,8 (10,2 sem o bônus dela); Clérigo 6,0; Druida 6,0; Guerreiro 5,8; Lutador 5,4; Caçadora 4,0;
  Mago 3,3; Espectral 2,4; Invocador 0,7.

## 79 ao 105 com os andares puxados (26/12, branch claude/project-thread-4u8iwn, sem publicar)
- Só com os puxados, sem mexer na tabela (66 partidas, sementes 7, 8, 9, 14, 15 e 16): 4,3 mortes por andar. Nas 33 em que o robô anotou
  qual andar era puxado: 6,4 neles e 4,1 nos outros; em 26% dos puxados ele desistiu (12 mortes).
- Alívio pequeno só neste trecho da tabela `EASE`: 81 a 90 em 0,90 de vida e 0,80 de dano; 96 a 105 em 0,98 e 0,95. O 79 ficou igual.
- **Resultado** (66 partidas, sementes 14 a 19, nenhuma travou): **3,6 mortes por andar**, 5,8 nos puxados e 3,1 nos outros; desistiu em 20% dos
  puxados e 6% dos outros. 7 de 1.626 andares com 5+ mortos sem experiência. A meta (perto de 4) é sugestão do coordenador.
- Por personagem: Clérigo 6,1, Duelista 5,8, Druida 5,2, Ladino 5,2, Guerreiro 4,7, Besteiro 3,7, Caçadora 2,7, Mago 2,3, Lutador 1,5,
  Espectral 1,1, Invocador 0,8.
- O relatório do robô agora escreve "ANDAR PUXADO" ao entrar em um, para separar os dois grupos.

## Trecho 1 a 27 com os andares puxados (26/12, versão 1c063bf, só medição, nada mudado)
- 66 partidas (sementes 7, 8 e 9, duas vezes): nenhuma queda nem travamento, experiência normal. Mortes por andar, sem mini chefes: 2 a 10 com 0,8;
  11 a 26 com 0,2 (meta sugerida: 1). Do 11 ao 26 o herói morre em 15% dos andares.
- **Puxados do trecho: 10, 15, 20 e 25. Quase não se sentem**: 0,2 por andar no 15, 20 e 25, igual aos outros. Nenhum injusto.
- **Níveis testados do 11 ao 26** (33 partidas de cada, tabela EASE, andar:vida:dano):

| Tabela | Mortes por andar | Puxados | Andares com morte | 1 golpe em 100 tira |
| --- | --- | --- | --- | --- |
| como está | 0,2 | 0,2 | 15% | 11% |
| 13:1.15:1.55 26:1.2:1.7 | 0,4 | 0,5 | 22% | 21% |
| 13:1.15:1.6 26:1.25:2.2 | 0,4 | 0,6 | 23% | 28% |
| **13:1.2:1.9 26:1.35:2.7** | **0,7** | **0,9** | 31% | 32% |

- **Proposta: a última**, com `{10, 1, 1}` antes e `{27, 1.2, 1.8}` depois, para emendar com o `{30, 1.15, 1.45}`. O pior golpe tirou 57% da vida, nenhum
  mata de vida cheia. Sobe de 0,4 (11 a 16) para 1,0 (23 a 26). Destoam nela: Besteiro 1,6 e Invocador 0,1. Só golpe direto entrou nessa conta.
- Estátua animada no 1º andar da masmorra tirou 31 de um herói com 25 de vida. É opcional, como no Shattered.
- **Aplicada na branch dcbmz9** (commit 99f0b79, a mando do coordenador, sem publicar, sem ok do James) e conferida em mapas novos (33 partidas do 1 ao
  32, sementes 10 a 12): nenhuma travou; 11 a 26 com 0,85 (erro 0,08), 28 a 31 com 0,87. Passagem sem salto: 1,1 no 26, 0,1 no 27 (chefe), 0,3 no
  28, 1,3 no 29, 1,2 no 30, 1,0 no 31. Mini chefes de 0,0 a 0,3.
- **Os puxados 15, 20 e 25 continuam sem se destacar**: 0,8, e os outros 0,9 (nos mapas antigos, 0,9 contra 0,6). Para o James sentir, falta mais força neles.
- **Um golpe injusto em 8.308**: no 23, uma estátua animada tirou 106 em cada 100 da vida da Druida. Sugestão: a estátua não receber o aumento
  de dano da tabela. O segundo pior golpe tirou 53%.
- **Os dois pontos acima foram acertados** (commit 6e46462, sem publicar, sem ok do James): puxados com a força toda do 15 em diante (antes, do 28) e
  estátua animada sem o aumento de dano da tabela, no jogo inteiro (o alívio continua valendo para ela).
- Medido em mapas novos (66 partidas, sementes 13 a 18, nenhuma travou): puxados 15, 20 e 25 com 1,05 (erro 0,14), os outros com 0,61 (erro 0,05);
  11 a 26 com 0,71 no total; 2 a 10 com 0,73. O 10 (0,5) segue igual aos vizinhos, de propósito leve.
- Golpes diretos do 2 ao 26, 30 mil: nenhum tirou a vida inteira. Do 11 em diante o pior tirou 62% (Mímico Dourado, no 25); no 1º andar da masmorra,
  76% (estátua). No 27 o Goo chega a 61%. Magia, gás e fogo não entram nessa conta.

## Andares 28 a 31 vindo do primeiro andar (26/12, junção 0f5f172, só medição, nada mudado)
- 44 partidas do 1 ao 32 e 44 curtas do 28 ao 32, mesmos personagens e sementes (19 a 22). Nenhuma travou. Mortes por partida em cada andar:

| Andar | Desde o 1º andar | Partida curta |
| --- | --- | --- |
| 28 | 0,4 | 1,1 |
| 29 | 0,7 | 2,5 |
| **30 (puxado)** | **1,9** (erro 0,4) | **5,7** (erro 0,6) |
| 31 | 1,0 | 2,6 |

- **O 30 não precisa de alívio**: fica em 1,9 (nas 33 partidas anteriores, 1,7), o mais duro dos quatro. Pior golpe direto: 40% da vida.
- **A partida curta exagera de 2,5 a 3,5 vezes neste começo.** O herói dela chega com 1 nível e 7 de vida a menos; arma e armadura são parecidas.
  Falta a ele o que se junta no caminho (anéis, varinhas, artefato, poções e pergaminhos). Isso é a causa provável, não foi isolada.
- **Atenção**: 28 ao 78 e 79 em diante foram acertados com partidas curtas. Se o exagero continua mais fundo, esses trechos estão mais fáceis do que a
  medida diz: o 28, 29 e 31 dão 0,7 e a meta sugerida é 2. Conferir com partidas desde o 1º andar antes de mexer ou publicar.
- Do 1 ao 27 nesta versão: 2 a 10 com 0,8; 11 a 26 com 0,65; puxados com 1,0 e os outros com 0,5.

## Andares 28 a 52 vindo do primeiro andar, e o herói guardado (26/12, junção 0f5f172, só medição)
- **Números vencidos**: o robô parava de descansar e pulava andares. Vale a medida com o robô consertado, no fim deste arquivo. A conclusão sobre o herói guardado continua.
- Seis personagens aqui (24 partidas, sementes 23 a 26) e cinco na conversa do 28 ao 52 (40 partidas, sementes 23 a 30, nota na branch ycsm8i). Nenhuma travou.
- **As 11 classes, com o mesmo peso: 1,1 morte por andar** (meta sugerida: 2). Puxados 1,6, chefes e mini chefes 1,2, outros 0,9.
- **O mesmo trecho medido de três jeitos**, com os seis personagens (erro entre parênteses):

| Do 28 ao 52 | Total | Puxados | Chefes | Outros |
| --- | --- | --- | --- | --- |
| Partida desde o 1º andar | 1,1 (0,2) | 1,6 (0,4) | 1,3 (0,3) | 0,8 (0,2) |
| Herói guardado, começando no 28 | 1,3 (0,3) | 1,8 (0,4) | 2,0 (0,5) | 1,0 (0,3) |
| Herói montado, começando no 28 | 2,7 (0,2) | 4,1 (0,4) | 3,5 (0,4) | 2,0 (0,2) |

- **O herói guardado serve no lugar da partida longa**: a diferença cabe na sorte. O montado exagera umas 3 vezes do 28 ao 36 e umas 2 vezes do 38 ao 51.
  O 28 ao 78 foi acertado com ele, então está mais fácil do que a nota de lá diz.
- **Como usar**: a partida longa grava o herói ao chegar no 28, 53, 79 e 106. `HEROIS=/mnt/project-files/jogador/herois bash tools/jogar_lote.sh SAIDA 28-52 todas "31 32"`.
  A pasta tem os do 28 e do 53 (11 classes). O herói volta com tudo o que juntou; o andar é gerado de novo, com a semente da partida.
  Se a dificuldade antes do 28 mudar muito, é preciso guardar heróis novos.
- Sorte entre mapas é grande: a Caçadora deu 1,1 numa rodada e 2,7 na outra. Não comparar personagens com menos de 8 partidas de cada.

## Andares 53 a 105 com o herói guardado (26/12, junção 0f5f172, robô com defeito: vale a medição seguinte)
- Guerreiro, Mago, Ladino, Duelista e Clérigo, 40 partidas (sementes 51 a 58, 4 heróis guardados de cada, 2 mapas por herói). Nenhuma travou. Os
  outros personagens estão na nota da branch 4u8iwn. Mortes por andar, erro entre parênteses:

| Trecho | Total | Puxados | Chefes | Outros |
| --- | --- | --- | --- | --- |
| 53 ao 78 | 2,2 (0,1) | 3,6 (0,2) | 1,6 (0,2) | 1,9 (0,1) |
| 79 ao 105 | 1,6 (0,2) | 2,8 (0,4) | 1,2 (0,2) | 1,3 (0,2) |

- **O 79 ao 105 está mais fácil que o 53 ao 78**: a dificuldade cai onde devia subir. Os mais leves são o 79 ao 84 e o 91 ao 95 (perto de 1).
- Total por personagem (53 ao 78, 79 ao 105): Clérigo 2,7 e 2,1; Ladino 2,7 e 1,5; Guerreiro 2,0 e 1,4; Mago 1,8 e 1,2; Duelista 1,7 e 1,6.
  A Caçadora deu 3,0 e 2,6, mas não vale: o robô não melhorava o arco dela. Fica fora da tabela e será refeita pela conversa do 79 ao 105.
- **A partida curta não serve**: começando no 53 com o herói montado (sementes 51 a 54, os mesmos cinco), deu 7,0 e 3,8 contra 2,0 e 1,7. O 53 ao 78
  tinha sido acertado com partidas desde o 28, em que o herói já juntava coisas por 25 andares: exagera menos, perto de um terço nos andares sem chefe (3,1 contra 2,3).
- Limite: em 11% dos andares o robô ficou parado ou não achou o caminho e pulou para o próximo, o que esconde algumas mortes.

## Andares 53 a 105 com o robô consertado (26/12, junção 8d37440 com o robô d1f1a88, só medição) — esta vale
- As onze classes, 88 partidas com heróis guardados (`herois_novos`): seis aqui (sementes 71 a 78) e cinco na conversa do 28 ao 52 (61 a 68). Nenhuma
  travou. **53 ao 78 com 3,0 mortes por andar** (erro 0,2; meta sugerida 3; puxados 4,6) e **79 ao 105 com 2,7** (erro 0,3; meta sugerida 4; puxados 4,0).
- As seis daqui, por tipo de andar:

| Trecho | Total | Puxados | Mini chefes | Chefe | Comuns |
| --- | --- | --- | --- | --- | --- |
| 53 ao 78 | 2,8 (0,2) | 4,5 | 2,6 | 1,9 | 2,4 |
| 79 ao 105 | 2,7 (0,3) | 4,0 | 1,9 | 4,1 | 2,5 |

- Por personagem (53 ao 78, 79 ao 105): Ladino 3,4 e 2,7; Clérigo 3,4 e 3,2; Caçadora 3,2 e 3,5; Mago 3,0 e 3,2; Duelista 2,6 e 1,8; Guerreiro 1,6 e 1,9;
  Druida 5,5 e 5,1; Besteiro 5,0 e 5,7; Lutador 2,0 e 1,1; Espectral 1,9 e 1,2; Invocador 1,3 e 0,6.
- **O 53 ao 78 não precisa endurecer mais.** Nenhum golpe direto tirou a vida inteira (pior: 93%, Gnoll Bruto no 66, contra a Caçadora; 1 em 100 tira 36%).
  Mais dano ali passa do limite; se um dia precisar, subir a vida.
- Os mais leves do segundo trecho são o 80 e o 82 ao 84 (perto de 1,5); os mais duros, o 87, o 103 e o Rei dos Anões no 105 (4 a 4,5).
- Limite: em 11% dos andares o robô ainda fica parado, ou não acha o caminho, e pula para o próximo.

## 53 ao 105 com heróis de partidas de verdade e o robô consertado (26/12, junção 0f5f172 e robô d1f1a88, só medição)
- **Erros do robô, consertados**: o contador de descansos e o de saída bloqueada só zeravam ao abrir porta trancada (depois de 150 descansos ele não recuperava
  mais a vida; depois de 40 saídas bloqueadas pulava os andares seguintes sem jogar); Besteiro e Caçadora punham as melhorias na arma de reserva; uma arma
  amaldiçoada prendia o herói até o fim (uma melhoria solta). Medidas de Besteiro e Caçadora anteriores não valem.
- 48 partidas, 8 de cada personagem. Druida, Lutador, Espectral e Invocador começam do herói guardado no 53; Besteiro e Caçadora jogam desde o 1º andar.

| Mortes por andar (puxados / outros) | 53 ao 78 | 79 ao 105 |
| --- | --- | --- |
| Besteiro | 5,0 (7,8 / 4,4) | 6,0 (8,7 / 5,5) |
| Caçadora | 3,2 (5,2 / 2,7) | 3,7 (5,6 / 3,3) |
| Druida | 3,8 (5,1 / 3,5) | 1,6 (3,0 / 1,3) |
| Lutador | 1,8 (2,3 / 1,7) | 1,0 (1,4 / 0,9) |
| Espectral | 1,6 (2,6 / 1,4) | 1,1 (2,1 / 0,9) |
| Invocador | 1,1 (1,7 / 1,0) | 0,4 (0,9 / 0,3) |

- Os 3,6 do 79 ao 105 (herói montado) exageravam: sem o Besteiro e a Caçadora dá 1,0, abaixo da meta sugerida de 4.
- Falta saber se o Besteiro é fraco ou se o robô joga mal com ele. Uma das 8 partidas da Caçadora deu 11,6 do 79 ao 105 porque ela ficou sem arma.

## 106 ao 125 mais difícil (27/12, 74nl7o, sem publicar)
- Com heróis de verdade (`herois_juncao/`) e o robô consertado, 18 partidas de antes e 18 de depois, nove personagens, sementes 71 e 72 (sem Besteiro e Caçadora, que já dão mais de 6): andares comuns do 106 ao 135 de 2,8 para 3,7 mortes; 106 ao 115 de 1,5 para 3,7; 116 ao 125 de 2,4 para 3,2; puxados de 6,0 para 5,8; Yog de 8,4 para 7,7.
- `EASE`: 106 em 0,95 de vida e 0,58 de dano; 118 em 0,95 e 0,72; 125 em 0,92 e 0,70; do 128 em diante, igual. Quase tudo em vida. Nos puxados do 106 em diante, a força a mais cai pela metade (`HardFloors.LATE`). Nenhum andar comum bate mais forte do que um puxado de antes.
- Uma opção mais forte (1,05 e 0,63 no 106) deu 5,0 nos comuns e 6,8 nos puxados: descartada.
- **Trava do 121 (Olho do Vazio):** `sprite.attack` sem retorno próprio dá um golpe comum fora da vez. Se ele mata um aliado que está atacando, o turno do aliado nunca acaba. Em gesto de chefe, passar sempre um `Callback`.

## Do 1 ao 52 com o robô consertado e o jogo completo (26/12, junção 8d37440 + robô d1f1a88, só medição)
- As onze classes, 88 partidas desde o 1º andar (sementes 61 a 68, metade em cada conversa), nenhuma travou. Mortes por andar, com o mesmo peso por classe (erro entre parênteses):

| Andares | Total | Puxados | Chefes e mini chefes | Outros | Total com o robô antigo |
| --- | --- | --- | --- | --- | --- |
| 2 a 10 | 0,7 (0,1) | 0,5 | 0,0 | 0,8 | 0,7 |
| 11 a 27 | 0,6 (0,1) | 0,9 | 0,2 | 0,6 | 0,6 |
| 28 a 52 | 1,4 (0,1) | 1,8 | 2,2 | 1,0 | 1,1 |

- **Picos**: mini chefes do 37 (4,1), 42 (2,8) e 47 (2,8), e o puxado do 30 (2,4). Os andares comuns do 28 ao 52 ficam em 1,0: é aí que falta dificuldade.
- Do 28 ao 52 por classe: Besteiro 2,9, Caçadora 2,9, Druida 2,3, Clérigo 1,9, Ladino 1,4, Mago 0,8, Duelista 0,8, Guerreiro 0,7, Lutador 0,6, Espectral 0,6, Invocador 0,2.
- **O herói chega quase igual ao antigo**: nível 17 no 28 e 27 no 52, mesma vida e armadura, meia melhoria a mais na arma. A diferença é o ouro, 7.800 contra 3.200 no 28, que o robô não gasta. A Caçadora agora chega com o arco melhorado.
- O robô ainda pula 7% dos andares do 28 ao 52, quase sempre por ficar parado no mapa. Sem eles a média vai de 1,4 para 1,5.
- No 27 ele também aparece como parado, mas quase sempre depois de vencer o chefe (a saída certa ali é o portal da vila).
- Heróis novos do 28 e do 53 (88 de cada): `/mnt/project-files/jogador/herois_novos/`. A pasta `herois` antiga não vale mais.
- Uma estátua animada do 2º andar tirou 85% da vida da Caçadora num golpe; do 11 ao 52 o pior golpe foi 60% (só nas seis classes desta conversa).

## 11 ao 52 mais difícil, sem aumentar os mini chefes (26/12, sem publicar)
- Pedido: o jogo não pode ficar fácil. Metas sugeridas: perto de 1 morte por andar do 11 ao 27 e de 2 do 28 ao 52. O 2 ao 10 ficou como estava.
- **Tabela nova** (`Scaling.EASE`, vida e dano): 13 com 1,4 e 2,2; 26 com 1,65 e 3,0; 30 com 1,25 e 1,85; 51 com 1,35 e 2,2; 53 com 1,17 e 1,55 (como já era, para o trecho seguinte não mudar).
- **Mini chefes**: em todo o jogo só vale metade do que a tabela aumenta nos andares de chefe e mini chefe; do 28 ao 52 agora vale um quarto. O Lich (37) fica com 90% da força normal.
- **Abelha**: o golpe dela sai da própria vida, que já cresce, e contava o aumento duas vezes (94% da vida num golpe). Agora não recebe o aumento de dano, como a estátua.
- **Conferido em sementes novas** (75 a 78, onze classes, 44 partidas em cada trecho, nenhuma travou), mortes por andar, erro entre parênteses:

| Andares | Antes | Agora | Puxados | Chefes e mini chefes | Outros |
| --- | --- | --- | --- | --- | --- |
| 11 a 27 (desde o 1º andar) | 0,6 (0,1) | 0,8 (0,1) | 1,5 | 0,3 | 0,8 |
| 28 a 52 (herói guardado) | 1,4 (0,1) | 2,0 (0,2) | 3,1 | 1,9 | 1,7 |

- Pior golpe direto: 71% da vida do 11 ao 27 e 78% do 28 ao 52, quase sempre piranha ou Mímico Dourado. Nenhum tira a vida inteira.
- Uma opção mais forte (51 com 1,45 e 2,5) dava 2,3 e golpes de até 95%: descartada. Do 11 ao 27, subir só o dano (3,3) dava o mesmo 0,8, com golpes de 83%; por isso a vida subiu mais que o dano.
- **Quem sofre mais** do 28 ao 52: Caçadora 5,3, Druida 4,1, Besteiro 3,1, Clérigo 2,5. Quem sofre menos: Invocador 0,5, Espectral 0,7, Guerreiro 0,9. São só 4 partidas de cada.
- O robô não gasta o ouro nem compra itens de reviver: quem compra joga mais fácil do que isto.

## 79 ao 105 um pouco mais difícil, com mais vida e mais inimigos (27/12, sem publicar)
- No jogo completo com o robô consertado o trecho dava 2,7 mortes por andar (medida das outras conversas), abaixo da meta sugerida de 4. Alvo: de 3 a 3,5.
- **O que mudou**: `Scaling.mobs()` põe 20% mais inimigos nos andares comuns do 79 ao 104 (os puxados já têm 25%; os de chefe não mudam). Na `EASE`, só a vida
  subiu: 80 a 84 em 1,3; 87 em 0,9 (já era dos mais duros); 90 em 1,1; 96 a 101 em 1,15; 103 em 1. O dano ficou como estava.
- **Medido** com heróis do jogo completo (`herois_novos`), onze classes, 44 partidas por linha, nenhuma travou:

| Opção | Sementes | Total | Puxados | Outros |
| --- | --- | --- | --- | --- |
| Como estava | 71 a 74 | 2,5 | 4,2 | 2,1 |
| +20% de inimigos, 80 a 84 com 1,1 de vida | 71 a 74 | 2,9 | 4,2 | 2,6 |
| +40% de inimigos, mesma vida | 71 a 74 | 3,3 | 4,4 | 3,0 |
| **Escolhida** | 71 a 74 | 3,2 | 4,9 | 2,8 |
| **Escolhida** | 81 a 84 | 3,2 | 4,4 | 2,9 |
| **Escolhida, já com o Invocador novo** | 91 a 94 | 3,5 | 4,9 | 3,2 |

- A de +40% foi descartada: os andares comuns ficavam com mais gente que os puxados, e o aviso do puxado diz o contrário.
- Golpe direto de inimigo: nenhum tirou metade da vida nas 88 partidas das sementes 71 a 74 e 81 a 84. Só cair no abismo tirou mais, até 65%, e isso não mudou.
- **Quem sofre mais** (sementes 91 a 94): Druida 7,5, Besteiro 5,5, Mago 4,8, Caçadora 4,4. Quem sofre menos: Invocador e Espectral 1,6, Lutador 1,6, Guerreiro 1,8.

## Teste final do 53 ao 80 no candidato 199b207 (26/12, só teste, nenhum número mudado)
- 99 partidas, as onze classes, heróis guardados, mapas novos (sementes 201 a 209): **nenhuma fechou, nenhuma travou**, todas até o fim.
- **1 golpe tirou a vida inteira**, em 147 mil: Gnoll Bruto enfurecido, 170 de 170, no Lutador, andar 65 (puxado), semente 205. O herói tinha ficado
  frágil (+33% de dano) por causa dos xamãs. Outros 7 golpes diretos tiraram de 91% a 97%, do Bruto e do Quebra-Rochas.
- Passagem do 78 para o 79 sem salto: 77 com 3,5; 78 (chefe) 1,5; 79 com 3,7; 80 com 2,8. O 53 ao 78 deu 3,1 mortes por andar.
- Vilas: em Caer Rhew as três missões na ordem certa, aceitas em todas as partidas e pagas; em Camulodun as da Orla, da Lady Fionnuala (1500 de
  ouro) e do Capitão, com compras no mercador. A do Capitão só foi aceita, porque os monges dele vivem do 85 em diante.
- Herói preso: não achei. O robô ficou parado em cerca de 1 andar em cada 8. Nas 33 partidas em que anotei o motivo havia caminho, às vezes por porta
  secreta, menos no 78: ali ele fica parado na sala trancada com o DM-300 vivo e alcançável. Falta ensinar o robô a ir atrás do chefe.

## 28 ao 52 com partidas desde o primeiro andar: Besteiro, Druida, Lutador, Espectral e Invocador (26/12, só medição)
- Junção 0f5f172 com o robô que guarda o herói (e54d9b4), do 1 ao 53, sementes 23 a 30: 40 partidas, nenhuma travou nem fechou.
- Mortes por andar do 28 ao 52: **1,2** (erro 0,2). Puxados (30, 35, 40, 45 e 50) 1,5; chefes e mini chefes 1,1; os outros 1,0. Meta sugerida: 2.
  28 a 35 0,8; 36 a 43 1,4; 44 a 52 1,2. O Lich (37) deu 1,6 e deixou de ser pico.
- **A média esconde dois grupos** (todos os andares; puxados): Besteiro 2,8 e 3,8; Druida 1,8 e 2,7; Lutador 0,8 e 0,6; Espectral 0,2 e 0,4;
  Invocador 0,1 e 0,3. Endurecer o trecho para chegar a 2 pesaria mais em quem já está na meta ou acima dela.
- As outras seis classes estão com a conversa do 1 ao 27; a média das onze só sai com as duas metades.
- 80 heróis guardados (28 e 53) em `/mnt/project-files/jogador/herois/`.
- **Ressalva (26/12, depois)**: o robô desta medição tinha erros. Melhorava a adaga do Besteiro, e não a besta, parava de descansar depois de
  150 descansos e pulava andares com saída bloqueada. O número do Besteiro não vale, e os outros precisam ser medidos de novo com o robô consertado.

## 1 ao 52 com o robô consertado e o jogo completo: Besteiro, Druida, Lutador, Espectral e Invocador (26/12, só medição)
- Junção 8d37440 (ouro, itens de reviver, missões, lojas) com o commit do robô d1f1a88, sementes 61 a 68: 40 partidas, nenhuma parou.
- Mortes por andar (puxados): 2 a 10 0,4 (0,3); 11 a 27 0,4 (0,7); **28 a 52 1,3, erro 0,2 (1,7)**; ali os chefes e mini chefes dão 2,0 e os outros 1,0.
- 28 ao 52 por personagem (puxados): Besteiro 2,9 (4,0), Druida 2,3 (2,8), Lutador 0,6 (0,9), Espectral 0,6 (0,6), Invocador 0,2 (0,3).
  O Besteiro agora chega ao 52 com a besta em +9 a +11 e continua o que mais morre: não era só o robô.
- Mais altos: 37 (Lich) 3,8; 40 (puxado) 2,8; 42 2,6; 47 2,3.
- O robô ainda pula 88 de 1.000 andares do 28 ao 52, quase sempre por ficar parado no mesmo lugar.
- 80 heróis novos (28 e 53) em `/mnt/project-files/jogador/herois_novos/`. Esta medida vence a da seção anterior.

## 53 ao 105 com heróis reais: Besteiro, Druida, Lutador, Espectral e Invocador (26/12, só medição)
- Mesmo jogo e robô da seção anterior, heróis novos do 53, sementes 61 a 68: 40 partidas, nenhuma parou.
- Mortes por andar, com erro por partida (puxados; outros): **53 a 78 3,2 ± 0,3 (4,7; 2,8)**; **79 a 105 2,7 ± 0,4 (3,9; 2,5)**. Metas sugeridas: 3 e 4.
  O segundo trecho sai mais leve que o primeiro.

| Personagem | 53 a 78 (puxados) | 79 a 105 (puxados) |
| --- | --- | --- |
| Besteiro | 5,0 (7,2) | 5,7 (7,7) |
| Druida | 5,5 (7,3) | 5,1 (7,4) |
| Lutador | 2,0 (3,2) | 1,1 (1,4) |
| Espectral | 1,9 (3,1) | 1,2 (1,8) |
| Invocador | 1,3 (2,7) | 0,6 (1,3) |

- O robô desistiu (12 mortes) em 136 de 2.120 andares, 52 deles puxados, e pulou 187 andares: as médias são um piso.
- 80 heróis novos (79 e 106) em `/mnt/project-files/jogador/herois_novos/`.

## Besteiro e Druida: era o robô (27/12, junção d45dbf156, sementes 61 a 76, nada mudado no jogo)
- **Besteiro, só o robô errava.** A Sentinela percebe inimigos, lojas e bancadas atrás da parede: o robô ia atrás, não chegava, passava a ignorar e
  depois andava na frente da torreta sem revidar. Também trocava de arma sem parar (nota que oscila com encantamento instável), não ia buscar a besta que a
  armadilha de desarmar joga longe (do 80 em diante) e não usava armadilha de urso, Vigília, gelo, salto nem o especial. Tudo ensinado no `Explorador.java`.
- **Druida, quase tudo o robô.** Ele desmontava o estilingue na primeira bancada (todos os heróis dela guardados até 26/12 vieram sem ele) e não usava
  animal, sementes nem abelhas. Sem virar urso ela morre quase o dobro. Virar urso contra qualquer inimigo foi um pouco pior do que guardar para os fortes.
- Mortes por andar, oito partidas de cada (primeiro número: robô errado, 8d37440; segundo, ou único: robô consertado):

| Trecho | Besteiro | Druida | Caçadora | Lutador | Espectral |
|---|---|---|---|---|---|
| 28 ao 52 | 2,7, 1,1 | 2,1, 0,9 | | | |
| 53 ao 78 | 4,5, 2,0 | 4,9, 3,0 | 3,1 | 1,8 | 1,5 |
| 79 ao 105 | 5,3, 2,0 | 4,9, 2,5 | 1,8 | 1,2 | 1,3 |
| 106 ao 135 | 2,6 | 4,5 | 4,2 | 3,3 | 4,3 |

- Druida: melhorias na foice e na armadura rendem um pouco mais do que divididas com o estilingue (dentro do erro em parte dos trechos). O 53 ao 105 dela usa 16 partidas.
- **PROPOSTA, SEM APLICAR:** 1% de dano por nível para a Druida (`ClassEdge.percentPerLevel`; o Guerreiro tem 2%): 53 ao 78 de 3,0 para 2,4; 79 ao 105 de 2,5 para 1,7;
  106 ao 135 de 4,5 para 4,1 (este dentro do erro). Com 2%: 2,2, 1,5 e 3,9. Tomar menos dano (120% para 110% ou 100%) ajudou menos.
- A Caçadora não tem o problema da parede. O que ela divide com o Besteiro é perder o arco na armadilha de desarmar; atirar em quem encosta não mudou nada.
- O robô ainda não usa o especial (`ClassSpecial`) do Lutador e do Espectral.
- Medidas depois disso usaram a tabela d45dbf156; os andares 11 a 52 e 79 a 105 ficaram mais difíceis na junção seguinte e não foram medidos aqui.
