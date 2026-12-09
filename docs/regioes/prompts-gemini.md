# Prompts para o Gemini: mapas do menu de regiões (08/12/2026)

Decisões: imagens SEM nenhum texto (os nomes entram depois com a fonte do jogo); formato vertical (celular em retrato); sem caminho, ícones, moldura, rosa dos ventos nem marcadores (o caminho, os nós e o herói entram por cima, animados). Gerar o mapa-múndi primeiro e mandar a imagem dele como referência de estilo para os 5 mapas de região.

## Bloco de estilo (colar no começo de todos)
Estilo: pixel art 16 bits, paleta limitada, aparência de jogo roguelike clássico (como Pixel Dungeon), mapa visto de cima, luz suave. NÃO escreva nenhum texto, letra ou número na imagem. NÃO inclua moldura, pergaminho, rosa dos ventos, ícones, linhas de caminho, marcadores, caveiras, portais nem elementos de interface: só o terreno. Bordas naturais e orgânicas, sem nenhuma linha reta entre as áreas; os terrenos se misturam aos poucos. Formato vertical 2:3, alta resolução.

## 1. Mapa-múndi
Um continente único, cercado por oceano que preenche toda a imagem (sem moldura). O continente se estica de baixo para cima em formato de S. As 5 regiões, de baixo para cima:
1. SUDOESTE (embaixo à esquerda), região mais fácil: pântano e esgotos a céu aberto, floresta densa, praia dourada, colmeias e teias de aranha, jardins. Uma vila pequena de casas de madeira no litoral, numa clareira bem visível.
2. SUDESTE (embaixo à direita): terras sombrias e nebulosas, com prisão em ruínas, cemitério e criptas, mansão assombrada, templo maldito, uma área fria. Um vilarejo maior numa clareira bem visível.
3. LESTE (meio, à direita): montanhas geladas e neve cobrindo uma área bem grande e clara, cavernas, aldeia de gnolls, um vulcão com rios de lava e covil de dragão, cristais coloridos. Uma cidade pequena de pedra numa clareira bem visível.
4. CENTRO/NORTE-CENTRO: planícies verdes com cidade de pedra, torres de magos, templos antigos, castelo e cidadela, vilas coloridas. Uma cidade com muralha numa clareira bem visível.
5. TOPO (norte), região mais difícil: terras infernais de lava e salões escuros, um abismo gigante, vazio roxo, laboratório futurista, estruturas alienígenas brilhantes, picos gelados e venenosos. Uma capital fortificada numa clareira bem visível.
Cada região com paleta de cores própria e bem diferente das vizinhas, e fronteira natural entre elas (rio, cordilheira ou mudança gradual de bioma). Os 5 povoados pequenos, claros e distinguíveis (do menor ao maior). Deixe espaço livre para um caminho que serpenteia de baixo (vila 1) até o topo (capital), mas NÃO desenhe o caminho.

## 2 a 6. Mapa de cada região (usar a imagem do mapa-múndi como referência de estilo e de paleta)
Modelo: "Aproximação da Região N do continente da imagem de referência, mesmo estilo e mesma paleta. Terra preenchendo toda a imagem. No canto inferior, o povoado da região, bem visível. Subindo em zigue-zague, M zonas de bioma bem distintas, cada uma ocupando uma faixa clara e grande, nesta ordem de baixo para cima: [lista]. No fim de cada zona, uma paisagem marcante (covil, torre, portão ou arena) onde ficaria um mini chefe, desenhada como cenário, sem ícone. Deixe espaço livre para um caminho serpenteando de zona em zona, mas NÃO desenhe o caminho."

- Região 1 (vila pequena de madeira, no litoral), 5 zonas: Esgotos (canais de esgoto a céu aberto, tubulações de tijolo, água verde); Floresta (floresta densa, clareiras, riacho); Praia (areia dourada, palmeiras, mar); Colmeia e aranhas (colmeias gigantes, teias); Jardins (jardins com cercas vivas e estufa).
- Região 2 (vilarejo), 5 zonas: Prisão (muralhas e celas); Cripta (cemitério e mausoléus); Assombração (mansão assombrada, árvores secas, névoa); Templo maldito (templo sombrio com runas, brilho verde); Frio e oriente (casa fria com neve, pavilhão oriental).
- Região 3 (cidade pequena de pedra), 5 zonas: Cavernas (rochas e bocas de caverna); Gelo (geleira e neve); Gnolls e kobolds (aldeia de madeira e tendas); Lava e dragão (vulcão, rios de lava, covil de dragão, forja); Gemas (cavernas de cristais coloridos).
- Região 4 (cidade com muralha), 5 zonas: Cidade (ruas e casas de pedra); Torres (torres de magos e biblioteca); Templos (templos de pedra antigos); Castelos (cidadela e castelo gótico); Vilas (vilas coloridas, festival, campos).
- Região 5 (capital fortificada), 6 zonas: Salões (lava e salões escuros); Abismo (abismo gigante); Vazio (vazio roxo com estrelas); Laboratório espacial (domos futuristas); Contenção alienígena (estruturas hexagonais brilhantes em ciano); Gelo e veneno (picos gelados e poças tóxicas).
