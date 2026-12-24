# Plano: água, fogo e interação entre elementos (09/12/2026)

> **Histórico.** Não descreve o jogo de hoje: é o plano de 09/12, já programado, e o branch `apk` foi aposentado.
> Atual: [../notas/cenario.md](../notas/cenario.md) e [../notas/varinhas.md](../notas/varinhas.md). Não pôr mais prévias grandes nesta pasta.

**Status (09/12 12h): blocos RÁPIDO e MÉDIO PROGRAMADOS e publicados na apk (`james/Elements.java` + ganchos). Bloco maior TAMBÉM programado (vapor por nível `Elements.Steam1/2/3`, neblina gelada = vapor sobre gelo, grama variação 5 por `tools/make_grama_v5.py` nas 5 regiões; mundos custom `worlds/tiles_*` não mudaram). Sem teste do James ainda.**

Programado: chama azul (+11, `Elements.BlueFlame`, `Burning.blue` x1,4), gelo escorregadio (`Freezing.evolve` -> `Elements.slip`, 25%/turno, inimigos e herói), gelo na água (+50% dano, congela 2x, contorno nas bordas da água), desintegração com piso queimado, raio que eletrifica a poça (`Electricity`, força 2-5), metal x1,25 no raio, gás + raio = explosão elétrica (`GasBlast.electricAt`), onda que move a água (`Elements.wave`), poças (Corrosão ácida, Terra Viva lama, Luz cega ao redor, Regeneração com plantas que prendem e grama mais alta perto da água), fogo ilumina caminho (marca o mapa) e área (soma ao campo de visão em `Level.updateFieldOfView`), fumaça visual na grama. Teia em cadeia já funcionava como no original (teia é inflamável). Lava não é afetada (`Elements.lavaFloor`). Vale para varinhas soltas e para o especial do cajado.

(Histórico: plano original abaixo.)

Pedido do James: raio conduz na água; gelo mais forte em inimigo na água; fogo + gelo vira vapor e efeitos condizentes; chama azul na varinha de fogo acima do nível 10.

## O que o jogo JÁ tem (conferido no código, 09/12)
- Raio: `WandOfLightning` já dá dano cheio a todos se o alvo está na água e o salto chega a 2 casas (1 fora d'água). A animação de condução da água é a nuvem `Electricity` (`actors/blobs/Electricity.java`): espalha por casas de água (vizinhas de 4), paralisa e dá dano, com `SparkParticle` (branco, aditivo, 0,05 s) em cada casa. Hoje só armadilhas a usam (`ShockingTrap` força 10, `StormTrap` 20). O raio em si usa `Lightning.Arc` (James: 3 níveis de brilho; forte dá clarão na tela).
- Vapor: `Speck.STEAM` (sprite branco 7x7, sobe 10–15 px/s, gira, cresce 1→2, some). Usado em `Heap.evaporateFX`, chefes e Yog. NÃO existe nuvem de vapor com efeito: só visual.
- Fogo na água: `Burning` apaga ao entrar na água (não-voador). Gelo: `WandOfFrost.iceGround` + `Fx.frostCell` (camada 0x78C8FF).

## Decidido (09/12)
- Vale para varinhas soltas e cajados (inclui o especial, mais forte/maior).
- Herói dentro da água também leva o raio (armadura Tempestade fica imune).
- Gelo em inimigo na água: +50% de dano e congela o dobro do tempo; a água ao redor vira gelo (usa `iceGround`).
- Vapor: intensidade depende do NÍVEL do ataque, nos dois sentidos (fogo em gelo/água; gelo/água em fogo, pelo nível do gelo).
- Chama azul: varinha de fogo +11 ou mais = chama mais quente, tom azul, bônus MODERADO de dano de queimadura.
- Desintegração: deixa RASTRO DE PISO QUEIMADO (terreno `EMBERS`) em todas as casas por onde o feixe passa (James 09/12). O feixe é uma linha reta; só evapora a água das casas POR ONDE A LINHA PASSA (nada dos lados), soltando vapor.
- Onda de choque: a água das casas atingidas pelo choque SOME do lugar e reaparece ANDANDO algumas casas para fora; quanto mais forte a onda, mais casas a água anda (e mais casas atingidas).

## Outras varinhas com água (APROVADAS pelo James em 09/12, 00h43)
- Corrosão: poça vira ácida (quem está nela é corroído), volta ao normal depois.
- Terra Viva: poça vira lama, inimigos lentos.
- Luz Prismática: reflete na água, cega área maior.
- Regeneração: plantas na poça que prendem (antes era só grama baixa, de propósito).
- Sem ganho: Míssil Mágico, Corrupção, Guarda, Transfusão (não entram).

## Implementação proposta (reaproveitando o original)
- Raio na água: ao zapar com alvo na água, semear `Electricity` na poça conectada (força pelo nível); sem animação nova. Paralisia e dano vêm do blob; o herói na água também.
- Vapor: nova nuvem (Blob) que só usa `Speck.STEAM`; baixo (<+3) = bloqueia visão, curto; médio (+3 a +6) = + queimadura leve; alto (+7+) = denso, queima mais, cega, dura mais, maior.
- Fogo em gelo: derrete (gelo vira água) + vapor. Fogo em água: apaga + vapor menor.
- Combo: fogo derrete gelo -> poça -> raio conduz -> gelo congela de novo.
- Chama azul (+11): partículas 0x3A7BFF + núcleo claro, maiores e mais duradouras que a laranja (0xEE7722, tam. 4, 0,6 s).
- Desintegração: usar as casas do `Ballistica` do feixe; trocar o terreno água por chão (molhado) só nelas.
- Onda: para cada casa de água atingida, remover a água e recriá-la a N casas de distância (direção para fora do centro, N pela força; só em casas livres, sem paredes).
- Bordas da água (conferido 09/12): cada casa é água inteira ou não; a borda é feita pelos 16 tiles de contorno (`DungeonTileSheet.stitchWaterTile`, vizinhos cima/direita/baixo/esquerda). Ao trocar o terreno com `Level.set` + `GameScene.updateMap(cell)`, o jogo já recalcula a casa e as 8 vizinhas (`DungeonTilemap.updateMapCell`). Então desintegração e onda devem SEMPRE mudar o terreno assim, para a água que sobra e a que reaparece ficarem com a borda certa.
- Gelo com a borda da água (James 09/12): hoje o gelo é um quadrado azul por casa (`Fx.FrostTile`, 0x78C8FF). Passar a desenhar o gelo com a mesma máscara de contorno da água (pelos vizinhos que também têm gelo), com textura de gelo clara e brilho na borda. Prévia: `previa-gelo-borda.png`.
- Equilíbrio: bônus moderados, nada apelão.

## Prévias (Mago, Gnoll, piso da caverna reais) — nesta pasta
- `previa-chama-azul.gif` (`previa_chama_azul.py`): laranja até +10 x azul +11.
- `previa-agua-elementos.gif` (`previa_agua.py`): raio, gelo, vapor (3 níveis), combo.
- `previa-varinhas-agua.gif` (`previa_varinhas_agua.py`): desintegração (só a linha), corrosão, onda (água anda), terra viva, luz, regeneração.
- Scripts: Python + Pillow + numpy; leem os assets do repositório (`core/src/main/assets`) e escrevem em /tmp/art.

- Cenas completas (esgoto real, ratos, água com contorno): `previa-gelo.gif`, `previa-desintegracao.gif`, `previa-onda.gif` (`previa_cenas.py`).

## Pendente
- Prévias aprovadas. Falta só o James mandar programar.

## Fogo ilumina (proposta, 09/12 01h08) — aguardando aprovação
- Conferido no código: gelo escorregadio já existe só como perigo de cenário (`james/Hazards.Ice`, nas regiões de gelo); o gelo da varinha (`Freezing`) não escorrega. Luz Prismática (só em andar escuro) e Tocha dão o buff `Light`, que aumenta a visão do HERÓI (raio 6). O fogo (`Fire`/`Burning`) NÃO ilumina.
- Proposta: casas em chamas e criaturas pegando fogo iluminam ~2 casas em volta enquanto queimam (somado à visão do herói em `Level.updateFieldOfView`, respeitando linha de visão). Quando apaga, volta o escuro. Prévia: `previa-fogo-ilumina.gif`.
- Parede rachada do cajado de fogo +15: JÁ implementada (08/12, `RubbleWall`); prévia refeita `previa-parede-rachada.gif`; alinhamento ainda não conferido no jogo.
- Fogo ilumina o CAMINHO (James 09/12 01h12, "assim como a luz"): conferido — a Luz Prismática (`affectMap`) marca no mapa as casas do feixe e as vizinhas (`mapped`), revela segredos e, em andar escuro, dá o buff `Light` (visão 6). Proposta para a varinha/cajado de fogo: enquanto o projétil voa, ilumina o rastro (luz quente que some logo depois) e marca no mapa as casas do caminho e vizinhas, como a luz; ao explodir, a área ilumina enquanto queima. Sem revelar segredos e sem aumentar a visão do herói (isso fica exclusivo da Luz). Prévia: `previa-caminho-luz-fogo.gif`.
- Fogo ilumina o caminho e a área: James GOSTOU (09/12 01h16).
- Gelo da varinha escorrega por pouco tempo (James 09/12 01h16): reaproveitar o perigo `james/Hazards.Ice` (hoje: só o herói, 25% por turno, desliza para uma casa livre ao lado). Proposta: o gelo deixado pela varinha/cajado fica escorregadio por ~5 turnos e vale para inimigos E herói; depois volta ao chão normal. Prévia: `previa-gelo-escorrega.gif`.
- Formato das prévias: lado a lado OU uma em cima da outra, tanto faz (James 09/12 01h48: o "cortadas" foi confusão).

## Mais interações (James 09/12 01h27)
- APROVADAS, prévias aprovadas (James 09/12 01h32 "gostei, salve"): 1) fogo queima a teia em cadeia (como no original); 2) grama queimando solta fumaça que NÃO bloqueia a visão; 3) gás + raio = explosão ELÉTRICA (azul, faíscas e arcos; diferente da de fogo); 4) armadura de metal (malha/placa) leva um pouco mais de dano de raio; 8) vapor + gelo = neblina gelada que deixa lento (Chill); 9) Regeneração perto da água cresce mais e mais rápido.
- NÃO: 5) onda derrubando a parede rachada.
- A verificar pelo James, não mexer: 6) Terra Viva em abismo; 7) gelo no abismo.
- Lava NÃO é afetada por raio/gelo/vapor (nas Minas de Lava a lava parece ser água recolorida: excluir esses andares/textura das regras de água).
- Já existem: barricada queima; gás corrosivo explode no fogo (`GasBlast`).
- Prévias: `previa-1-teia.gif`, `previa-2-fumaca.gif`, `previa-3-gas-raio.gif`, `previa-8-vapor-gelo.gif`, `previa-9-agua-regeneracao.gif` (`previa_elementos2.py`).
- Grama (em verificação, 09/12): existem duas versões no repo. `REFERENCE_tiles_sewers.png` (folha de referência: grama rala escura, grama alta verde-escura, grama pisada cinza) e os tiles que o jogo realmente carrega em `environment/sewers/` (grass.png = brotos verde-claros, flat_high_grass.png = grama alta verde-limão, flat_furrowed_grass.png = brotos amarelados). Comparação: `comparar-grama.png`. Decisão pendente do James.
- Grama ESCOLHIDA (James 09/12 01h38): variação 5 de `variacoes-grama.png` = grama baixa da folha de referência (tile 2) + grama alta atual escurecida (`flat_high_grass.png` com verdes x0,72/0,78/0,62) + grama pisada da referência. NÃO programado.
- Pisar na grama (APROVADO como está, James 09/12 01h42; só a aparência muda para a variação 5) (conferido em `HighGrass.trample`): grama alta bloqueia a visão; ao pisar vira grama baixa (Caçadora: vira grama pisada, e pisar de novo não muda), solta folhas (`LeafParticle`, cores do andar) e pode soltar semente (~1/25) ou frutinha com talento. Prévia: `previa-grama-pisar.gif`.

## Gelo novo (James 09/12 12h33) — PROGRAMADO 12h55 (`james/IceSheet.java`, `custom_tiles/james_ice.png` 32 tiles por vizinhos, `james_ice_crystal.png`)
- Água congela DE VERDADE (anda por cima, raio não conduz, fogo não apaga) por 6–10 turnos conforme o nível; depois volta a ser água.
- Mesmo gelo no piso, derrete bem mais rápido (3–5 turnos). Escorrega nos dois.
- Visual: contorno irregular (sem simetria, sem quinas), cobre a casa inteira (nada aberto), meio transparente, degradê, brilhos, rachaduras, borda clara em cima/escura embaixo.
- Um cristal BRANCO só no centro do ataque (modelo 5 de `cristais.png`), aparece durante o golpe e some quando o gelo termina de se formar.
- Prévia: `previa-gelo-redondo.gif` (`previa_gelo_redondo.py`).

## Marcas da explosão (James 09/12 12h42) — PROGRAMADO
- Especial do cajado de fogo deixa fuligem em círculo (borda irregular) no piso e nas paredes alcançadas (`james/ScorchMark`, textura `custom_tiles/james_scorch.png`, 3 intensidades pela distância). Somem em ~20 turnos (`ScorchMark.Clock`). Escombros (`RubbleWall`) não são mais criados.
- Fogo continua queimando 1+cargas turnos (3–4 no especial), como já era. Grama queima e vira cinza como no original.
- Prévias: `previa-marcas-explosao*.gif` (`previa_marcas_explosao.py [parede|grama]`).

## Grama pisada com cogumelos e flores (James 09/12 15h12) — PROGRAMADO
- Grama baixa = variação 5 (rala). Grama pisada: Esgoto/Prisão cinza seca; Cavernas cogumelos verdes; Cidade flores coloridas (rosa, amarela, lilás, branca, laranja); Salões cogumelos laranja. Mesmo nos 24 cenários de `worlds/` (lista em `tools/make_flora.py`).
- Variações: alternativa (~50%), seca (~15%), e ao pisar vira a versão amassada (terreno vira grama baixa como no original; `james/Flora.Trodden` guarda a marca).
- Os brotos de `terrain_features` não são mais desenhados por cima da grama (a grama vem só dos blocos).
- Prévias: `grama-pisada.png`, `pisada-variantes.png`, `cenarios-cogumelos-flores.png`.
