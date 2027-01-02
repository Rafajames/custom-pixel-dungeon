# Índice da pasta `james/`

Onde mora cada coisa feita para este jogo. Caminho: `core/src/main/java/com/qsr/customspd/james/`.

- Só localizar: o que o James decidiu fica na nota do assunto, e as regras de código em [regras-tecnicas.md](regras-tecnicas.md).
- **Não mover nem renomear arquivos daqui**: o nome completo da classe vai gravado na partida.
- **Arquivo novo entra aqui, com uma linha.** O `scripts/check.sh` fica vermelho se faltar (`tools/novo-item.py` já põe a linha).

## Personagens e poderes
Notas: [poderes-talentos.md](poderes-talentos.md), [personagens/](personagens/).

| Arquivo | O que é |
|---|---|
| `Fists` | Tabela de todos os poderes (número, nome, custo, dono) e o despacho deles; também o soco do Lutador |
| `PowerCore` | Energia dos poderes e o poder deixado no botão de ação |
| `PowerShortcut` | Poder colocado numa vaga da barra |
| `WndPowers` | Menu de poderes do Lutador, do Espectral e do Invocador |
| `WndBowPowers` | Menu de poderes do Besteiro |
| `WndTome` | Janela do antigo livro de poderes. Sem uso hoje |
| `Powers` | Habilidades de armadura (coroa) dos personagens novos |
| `ClassEdge` | Números que deixam os personagens parelhos: parte dos poderes, bônus por nível, limite de esqueletos |
| `ClassTalents` | Talentos próprios dos personagens novos |
| `EternalIce` | Bloco de gelo do Gelo Eterno em volta do congelado (Espectral). Arte: `tools/make_gelo_eterno.py` |
| `HitReason` | Por que o golpe acertou, errou ou doeu: escolhe o desenho ao lado do número |
| `CreatureList` | Páginas de inimigos, plantas e armadilhas do diário, com anotações do jogador |
| `Version` | Número da versão que o jogador vê (1.0, 1.1...); subir a cada publicação |
| `ExclusiveTalents` | Talentos das faixas 5 e 6 que só um personagem tem: Espectral e Guerreiro |
| `Treasure` | Tesouro próprio de cada personagem (Faixa, Máscara, Sino e outros) |
| `StartKit` | Itens do começo da partida |
| `Strength` | Arma inicial cresce com a força |
| `Strike` | Golpe próprio de cada arma, desenhado no lugar do herói; combo de cinco, um golpe por turno. `ON = false` volta ao ataque antigo. Nota: `visualizador.md` |
| `HeroArt` | Liga os heróis redesenhados. `FINE = false` tira os detalhados (`herois-detalhados.md`) e volta aos de 16x15; `ON = false` volta aos mais antigos |
| `HD` | Quadro dos personagens novos: 16x15 no mundo, com 32x30 pontos nos detalhados |
| `FighterPowers` | Lutador: efeitos dos poderes |
| `FighterTalents` | Lutador: talentos próprios |
| `ArcherShots` | Besteiro: efeitos dos poderes |
| `ArcaneBow` | Besteiro: a besta evolui por faixa; níveis em que os poderes liberam |
| `Besteiro` | Besteiro: subclasses Sentinela e Artífice, Torre de Besta |
| `Arrows` | Besteiro: munição dos poderes |
| `StuckArrow` | Desenho da flecha cravada no inimigo |
| `SpectralPowers` | Espectral: efeitos dos poderes |
| `FrostMist` | Espectral: a nuvem da Névoa Gélida |
| `SpectralDouble` | Espectral: o Duplo Espectral |
| `Phasing` | Espectral: forma de espectro da Máscara |
| `SummonerPowers` | Invocador: efeitos dos poderes, Necromante e Doppelgänger |
| `PactCopy` | Invocador: Cópia do Pacto (explora, luta, pega e entrega itens) |
| `PactGear` | Equipamento das cópias, guardado com o herói: arma ou varinha, armadura e postura (até 2) |
| `PactWand` | Tiro de varinha da cópia: desenho, dano e efeito de cada varinha de dano |
| `WndPactCopy` | Menu do equipamento das cópias, igual ao do Fantasminha, aberto pelo Sino dos Pactos |
| `Servant` | Aliados que lutam ao lado do herói |
| `KnightServant` | Necromante: Cavaleiro de Osso |
| `BoneKnightSprite` | Desenho do Cavaleiro de Osso |
| `SoulFx` | Efeito das almas na invocação |
| `Druid` | Druida: kit, mato alto e escolha da subclasse |
| `DruidTalents` | Druida: talentos próprios |
| `Slingshot` | Druida: o estilingue |
| `WndSlingshot` | Druida: menu de munição do estilingue |
| `SlingQuick` | Druida: munição deixada no botão de ação |
| `ElementalForm` | Druida Elemental: a transformação |
| `Alchemist` | Alquimista: kit, beber e jogar cada poção |
| `Alembic` | Alambique de bolso do Alquimista: essência, frascos e frasco surpresa |
| `WildFlask` | Frasco surpresa do Alquimista: efeito sorteado (fogo, gelo, perturbado, paralisia, choque) e o visual |
| `FlaskMarks` | Marcas do frasco surpresa: Corroído (armadura pela metade), Fumaça (erra mais), Instável (+30% na próxima poção) |
| `FlaskQuick` | Alquimista: frasco deixado no botão de ação |
| `WndAlembic` | Menu do alambique |
| `WndFlasks` | Lista do que cada poção do Alquimista faz |
| `Melting` | Alquimista só usa arma leve; a pesada derrete e vira essência |
| `Mixtures` | As 6 misturas do Mestre das Misturas (dois frascos viram um) |
| `Tonic` | Alquimista fortalecido pela poção que bebeu |
| `TonicFx` | O elemento girando em volta do Alquimista |
| `FormFx` | Druida Elemental: efeito da transformação |
| `GrassFx` | Druida em forma de grama: galhos do rastro e vinhas do Espinheiro |
| `Thorns` | Rastro da Druida em forma de grama: prende e arranha quem pisa |
| `ElementalPowers` | Druida Elemental: efeitos dos poderes |
| `ElementArt` | Druida Elemental: desenho dos ataques de cada elemento |
| `LavaSpikes` | Druida Elemental: Espinhos de Lava |
| `WindWaves` | Druida Elemental: desenho do vento |
| `MetaForm` | Druida Metamorfa: lobo, urso e pássaro |
| `AnimalPowers` | Druida Metamorfa: especial de cada animal |
| `Sim` | Sala de simulação: herói, inimigos, chefes, andar, medidor de dano. Nota: `sala-simulacao.md` |
| `SimHud` | Sala de simulação: botão Sala e contador na tela |
| `WndSim` | Sala de simulação: menu e páginas |
| `WndSimList` | Lista rolável com desenho, nome e nota (usada pela sala) |
| `Grove` | Druida: missão do Bosque Escondido, que abre a faixa 4 |
| `Trials` | Fases próprias da 4ª região (Guerreiro, Besteiro, Espectral): quem dá, passagem e andamento; quem vence abre a faixa 4. Mapas em `levels/TrialLevel` |
| `TrialTalents` | Os 3 talentos da faixa 4 de cada fase própria (Guerreiro, Besteiro, Espectral) |
| `TrialMobs` | Inimigos, portão, rei e torcida das fases próprias |
| `GroveGuardian` | Druida: o Guardião do Bosque (golem com a árvore nas costas). Arte: `tools/make_golem_bosque.py` |
| `HotStone` | Chão em brasa que a lava do Guardião do Bosque deixa por 3 turnos |
| `Mines` | Minas do Ferreiro: missão, alçapão, cavar com a picareta e recompensas. Dos cristais (1ª região), dos gnolls (2ª) e dos fungos (3ª) |
| `SpiritFocus` | Caçadora: Tiro Espiritual, a regra |
| `ClassSpecial` | Especial de quem não tinha (Lutador, Besteiro, Espectral, Druida; Invocador, Guerreiro e Ladino sem subclasse): carga, botão e golpe |
| `SoulLink` | Invocador: Elo de Almas, os aliados recebem o dano |
| `BeeSwarm` | Druida: Enxame, as abelhas que ferroam por 5 turnos |
| `SpecialFx` | Desenhos dos especiais de `ClassSpecial` |
| `SceneFx` | Desenho de efeito do herói volta quando a tela é montada de novo (abrir a partida, virar o celular). Efeito novo com desenho próprio na tela: `implements SceneFx.Drawn` |
| `SpiritCharge` | Caçadora: desenho do arco carregando |
| `SniperFx` | Caçadora: desenho da flecha de luz |
| `HolyPowers` | Efeitos dos poderes sagrados antigos. O Clérigo usa os feitiços do Shattered |
| `HolyGround` | Área do poder Solo Sagrado |
| `StoneWall` | Blocos da Muralha de Pedra |
| `ElementalOrb` | Tesouro do antigo Berserker Elemental |
| `Snare` | Quem luta de longe prende quem encosta: regra e números (Caçadora, Druida, Mago) |
| `BearTrap` | Besteiro: pulo para trás e armadilha de urso, no botão de ação |
| `SnareFx` | Desenho do inimigo preso: veneno, vinhas, escudo e armadilha |
| `Hit` | Lista os inimigos perto de uma casa |

## Itens, forja e comida
Notas: [itens-ferreiro.md](itens-ferreiro.md), [equilibrio.md](equilibrio.md).

| Arquivo | O que é |
|---|---|
| `Weapons` | Armas novas e as elementais; molde `Weapons.Base` e a habilidade da Duelista de cada uma (`Skill`) |
| `AldricBlade` | Lâmina de Aldric, prêmio do chefe final |
| `Enchants` | Encantamentos e maldições do Shattered 4.0 |
| `SharpenRune` | Runa de Afiar |
| `AncestralArmor` | Armadura Ancestral (fogo) |
| `FrostArmor` | Armadura de gelo |
| `StormArmor` | Armadura de raio |
| `VampireArmor` | Armadura que cura quem veste |
| `ElementArmor` | Imunidade das armaduras especiais ao próprio elemento |
| `Rarity` | Grau do item: Comum, Raro, Épico, Lendário |
| `Forja` | Regras da forja e "de onde vem o dano" |
| `WndForja` | Janela da forja |
| `Merge` | Juntar dois itens iguais (arma, anel, varinha, cajado) num melhorado: regras e preço |
| `WndMerge` | Janela de juntar itens |
| `WndMineRewards` | Janela do Ferreiro que troca o crédito da mina por picareta, fragmentos, peça rara ou ouro |
| `FragmentTable` | Tabela de quanto cada item rende em fragmentos |
| `WndFragments` | Janela da tabela de fragmentos, aberta pelos Registros do diário |
| `SalvageBench` | Bancada que desmonta itens |
| `Smithy` | Menu igual de todos os ferreiros: assuntos próprios, forja, juntar |
| `BenchSprite` | Desenho da bancada |
| `Fragments` | Fragmentos que pagam a forja |
| `ArcaneCore` | Item da missão do Grande Cajado |
| `MasterKey` | Chave Esqueleto |
| `TeleportRune` | Runa de teleporte |
| `WndRuneTown` | Runa cheia (10 cargas): menu das vilas abertas, só de ida |
| `TransmutationRecipe` | Receita do Pergaminho da Transmutação |
| `Comidas` | Comidas do Shattered e frutas |
| `Alquimista` | A alquimista da vila inicial: 3 missões, abertas juntas (frutas, poções, ouro) e o teste automático dela |
| `Cozinha` | Comida e bebida à venda na vila inicial: Taverneiro e Padeira |
| `Bebidas` | Bebidas da alquimista (milkshake, vitamina, café, chá) e o efeito curto de cada uma |
| `Festas` | Datas das festas |
| `Appraiser` | Avaliador: 1ª avaliação (tipo e nível), 2ª avaliação (grau), compra e vende |
| `Merchant` | Mercador viajante |
| `MerchantSprite` | Desenho do mercador |
| `WndShop` | Janela de compra, com o botão Roubar |
| `AutoLoot` | Pega tudo do chão onde o herói pisa |
| `RepeatUse` | Reabre a janela para usar o próximo pergaminho ou poção |
| `ItemFx` | Brilho e partículas nos ícones |

## Varinhas, cajados e elementos
Notas: [varinhas.md](varinhas.md), [cenario.md](cenario.md).

| Arquivo | O que é |
|---|---|
| `Staves` | Varinhas novas; molde `Staves.Base` |
| `GreatStaff` | Grande Cajado Arcano |
| `StaffSpecial` | Especial de área e ataque de 10 cargas |
| `StaffArt` | Desenho dos disparos do cajado, ponto a ponto |
| `StaffFx` | Animação dos disparos do cajado |
| `MageCast` | Movimento do Mago com o cajado e o círculo nos pés |
| `StormArt` | Desenho da Chuva de Meteoros, ponto a ponto |
| `MeteorStorm` | Chuva de Meteoros na tela: ordem dos impactos e o golpe |
| `RockShot` | Desenho da pedra da varinha de terra |
| `WindWand` | Varinha do Vento |
| `VoidHole` | Buraco da Varinha do Vazio |
| `Breach` | Paredes que a Desintegração abre |
| `RubbleWall` | Desenho da parede em escombros |
| `ScorchMark` | Marca de fuligem da explosão |
| `IceSheet` | Camada de gelo no chão |
| `Elements` | Regras entre água, fogo, gelo, raio e vapor |
| `GasBlast` | Gás que explode |
| `CountdownBlob` | Base das nuvens e marcas com prazo |
| `Fx` | Animações feitas só com partículas |

## Mundo, andares e cenário
Notas: [regioes-andares.md](regioes-andares.md), [cenario.md](cenario.md), [equilibrio.md](equilibrio.md).

| Arquivo | O que é |
|---|---|
| `Floors` | Número do andar no caminho principal (137) |
| `Regions` | As 5 regiões, as 26 mini regiões e a trava |
| `WndWorld` | Menu dos andares: mapa-múndi |
| `WndRegion` | Menu dos andares: mapa da região |
| `MapWnd` | Base das duas janelas de mapa |
| `WndFloors` | Atalho de teste para escolher andar |
| `Portal` | Portal arcano da vila, dos povoados, do chefe e de volta para a vila depois do mini chefe (`WndHome`): arco, redemoinho, o herói entrando (`travel`) e saindo pelo portal da vila (`arrive`, `leave`) |
| `HardFloors` | Andares puxados: um andar comum mais difícil entre dois chefes ou mini chefes |
| `Scaling` | Força dos inimigos andar a andar |
| `NewMobs` | Cinco inimigos novos, um por região |
| `Hazards` | Perigos: gelo escorregadio, fendas, desabamento |
| `Ambient` | Clima dos andares (neve, brasas, névoa) |
| `Flora` | Gramas e flores |
| `SceneryNames` | Nomes dos cenários |
| `StairsCompass` | Seta que aponta a escada |
| `Place` | Procura casa livre para pôr moradores |

## História, povoados e missões
Notas: [historia.md](historia.md), [povoados.md](povoados.md).

| Arquivo | O que é |
|---|---|
| `Story` | A história: Aldric, Brígida, resgates e o final |
| `Ending` | Fim do amuleto, volta no tempo e recompensas |
| `FakeAmulet` | O amuleto falso do andar 27 |
| `Candles` | Missão das velas do templo: três velas valem um Ankh |
| `RescueTasks` | A tarefa antes de cada resgate |
| `Priestess` | A Sacerdotisa Brígida |
| `QuestLine` | Missões de cada vila, todas abertas juntas: quais são, quem dá e quem ainda tem pedido |
| `WndQuestBoard` | Quadro de avisos das cinco vilas: ver, aceitar e acompanhar as missões |
| `Prize` | Arma rara, épica ou lendária que as missões pagam, conforme a classe |
| `Towns` | Povoados 2 a 5: moradores, missões e portal |
| `Vila` | As cinco vilas: mapa em texto, telhados que somem ao entrar, nomes do que há nelas e posições |
| `Villager` | Moradores da aldeia |
| `VillagerSprite` | Desenho dos moradores |
| `HammerQuest` | Missão do martelo do Ferreiro |
| `Masters` | Pergaminho dos Três Mestres: três ecos e 3 pontos de talento extras |
| `FixedSprite` | Figuras de um quadro só |

## Chefes
Nota: [chefes.md](chefes.md).

| Arquivo | O que é |
|---|---|
| `Guardian` | Aldric, o Cavaleiro Caído (chefe final) |
| `GuardianSprite` | Desenho do Aldric |
| `MiniBoss` | Marca de chefe e o prêmio |
| `boss/Bosses` | Quem é chefe onde, arenas e recompensas |
| `boss/BossKinds` | Os chefes e o jeito de vencer cada um |
| `boss/BossKindsHelper` | Ponte para o andar de chefe |
| `boss/BossMob` | Base dos chefes: força, fases, golpes avisados |
| `boss/BossSprites` | Desenhos dos chefes |
| `boss/Maps` | Mapas das arenas, em texto |
| `boss/Props` | Objetos das arenas |
| `boss/ArenaStuff` | Itens, perigos e ajudantes das arenas |
| `boss/RareMobs` | Primeiros chefes, hoje inimigos raros |

## Título, ajustes e atualização
Notas: [interface.md](interface.md), [equilibrio.md](equilibrio.md).

| Arquivo | O que é |
|---|---|
| `AbyssTitle` | Efeitos da tela de título |
| `AbyssChanges` | Tela de Mudanças |
| `News` | Asterisco de novidade no botão Mudanças |
| `UpdateButton` | Procura, baixa e instala a versão nova |
| `Cheats` | Opções do Modo James (dificuldade, cargas infinitas e outras) |
| `CheatsTab` | Aba do Modo James em Ajustes |
| `Compat` | Pontes entre o código do Shattered novo e a base 2.1 |

## Testes e prévias (`testes/`)
Não mudam a partida. Nota: [publicacao-ci.md](publicacao-ci.md). As prévias rodam no `teste.yml`, campo `vitrine`.

| Arquivo | O que é |
|---|---|
| `testes/AutoTest` | Teste dos andares; chama todos os outros |
| `testes/AlchemyShow` | Prévia do especial, da coroa e dos dois frascos do Alquimista. Vitrine `alquimia` |
| `testes/WildShow` | Prévia do frasco surpresa, do botão e da lista de poções. Vitrine `frasco` |
| `testes/AlchemistShow` | Prévia da alquimista na vila (`JAMES_VITRINE=alquimista`) |
| `testes/VilaShow` | Passeio pela vila inicial grande: casas, lojas e saídas (`JAMES_VITRINE=vila`) |
| `testes/VilasShow` | Conferência das outras quatro vilas: casas, moradores, quadro e saídas (`JAMES_VITRINE=vilas`) |
| `testes/BoardShow` | Prévia do quadro de avisos da vila (`JAMES_VITRINE=quadro`) |
| `testes/QuestShow` | Prévia das missões sem ordem na vila (`JAMES_VITRINE=missoes`) |
| `testes/ItemCheck` | Confere todos os itens |
| `testes/PowerCheck` | Mede dano e efeito dos poderes e dos especiais de cajado |
| `testes/SaveCheck` | Sair no meio do turno não estraga a gravação |
| `testes/ReopenCheck` | Salvar, abrir e comparar |
| `testes/ArenaReturn` | Sair da luta de um mini chefe sem vencer e voltar, pelo mapa e pela escada de baixo |
| `testes/CopyCheck` | Entrega de itens da Cópia do Pacto |
| `testes/CopyGearCheck` | Equipar a cópia: menu, 12 varinhas, posturas e queda. Vitrine `equipar` tira as fotos |
| `testes/Balance` | Tabela de equilíbrio |
| `testes/Bancada` | Mede cada arma, armadura e varinha |
| `testes/BotAlquimista` | Como o robô joga com o Alquimista: curas, frascos, misturas e ácido |
| `testes/Builds` | Talentos de cada build usada pelo Duelo |
| `testes/Duelo` | Compara a força dos 11 personagens em lutas de verdade. Vitrine `equilibrio` (`duelo.csv`) |
| `testes/ShotCheck` | Tiro comum da Caçadora e do Besteiro contra armadura: nenhum acerto pode dar 0. Vitrine `tiro` |
| `testes/CrownShow` | Habilidades da coroa: dano com o soco x com a arma, efeitos novos e talentos trocados. Vitrines `coroa_FIGHTER`, `coroa_ARCHER`, `coroa_SPECTRAL`, `coroa_SUMMONER` |
| `testes/ArmsShow` | Habilidade da Duelista em cada arma criada para o jogo: efeito, carga e ficha. Vitrine `duelista` |
| `testes/TierPowerShow` | Névoa Gélida, Queda Espectral, Corrente do Pacto e Ataque Conjunto: prévia e conferência. Vitrines `poderes_SPECTRAL` e `poderes_SUMMONER` |
| `testes/ReachShow` | Caçadora e Besteiro: golpe com a arma da mão até onde ela alcança, tiro mais longe. Vitrine `alcance` |
| `testes/GloveCheck` | Dano por turno do Lutador com cada luva e manopla. Vitrine `luvas` |
| `testes/Explorador` | Robô que joga de verdade (`jogador.yml`). Vitrine `jogador:CLASSE` |
| `testes/Partida` | Simulação dos 137 andares. Vitrine `partida` |
| `testes/Jogador` | Escolhas do jogador na simulação |
| `testes/Vitrine` | Base das cenas e prévia das varinhas. Vitrines `vazio`, `vazio_gas`, `escolha`, `carga`, `carga_fogo` e `extra`; outro nome mostra o vento |
| `testes/AppraiserShow` | Prévia do Avaliador: aviso da opção oculta, ficha antes e depois da 2ª avaliação, e a ficha pelo uso e pelo pergaminho. Vitrine `avaliador` |
| `testes/ShatteredCheck` | Conteúdo trazido do Shattered 4.0 (janeiro de 2027): efeitos da varinha amaldiçoada, lembranças, receitas, peça endurecida. Roda em todo teste |
| `testes/CrystalRoomCheck` | Salas das portas de cristal: desenho em todos os tamanhos e sorteio sem duas no mesmo andar, em todo teste. Vitrine `cristal` monta andares de verdade |
| `testes/RoomsShow` | Vitrine `salas`: monta centenas de andares com as salas novas do Shattered, confere o caminho até a saída e fotografa uma de cada |
| `testes/LoadShow` | Vitrine `telas`: a pintura e a história de cada região na tela de carregamento |
| `testes/NewsShow` | Vitrine `novidades`: filme com inimigos, bombas e telas que vieram do Shattered 4.0 |
| `Soundtrack` | Músicas do Shattered 4.0: terceira música da região, versão tensa das missões e da subida, e final dos chefes |
| `testes/MedalShow` | Armaduras da coroa e medalhas de vitória próprias: conferência em todo teste e vitrine `medalhas` |
| `testes/WandIdShow` | Quando uma varinha nova se identifica com o uso, antes e depois de ganhar experiência. Vitrine `varinhaid` |
| `testes/BenchShow` | Bancada, Forja e Avaliador juntos: o que aceitam, quanto rende o desmonte, grau oculto e o Avaliador na vila. Vitrine `bancada` |
| `testes/AmuletShow` | Prévia do amuleto falso. Vitrine `amuleto` |
| `testes/ArenaShow` | Prévia dos mini chefes. Vitrines `chefes` e `chefes2` (só os novos) |
| `testes/BossPortalShow` | Portal de volta depois do mini chefe: confere as 21 arenas, e grava a ida à vila e a volta. Vitrine `portalchefe` |
| `testes/BowShow` | Prévia do Besteiro. Vitrine `arco` |
| `testes/CopyShow` | Prévia da Cópia do Pacto. Vitrine `copia` |
| `testes/DanoShow` | Teste de dano com herói de nível 50. Vitrine `dano` |
| `testes/DruidShow` | Prévia da Druida. Vitrines `druida`, `estilingue`, `talentos` e `metamorfa` |
| `testes/FistShow` | Prévia do Lutador. Vitrine `lutador` |
| `testes/ForjaShow` | Prévia da forja (vitrine `forja`) de juntar itens (vitrine `juntar`) e do menu dos quatro ferreiros (vitrine `ferreiros`) |
| `testes/GroveShow` | Prévia do Bosque Escondido. Vitrine `bosque` |
| `testes/TrialShow` | Prévia das fases próprias. Vitrine `prova:WARRIOR`, `prova:ARCHER`, `prova:SPECTRAL` |
| `testes/GuardianShow` | Prévia do Guardião do Bosque. Vitrine `guardiao` |
| `testes/StrikeShow` | Golpes por arma. Vitrine `golpes` (filme) e `golpes_tudo` (todas as armas e heróis; `golpes_tudo1` a `3` em partes; `golpes_andar` só o recomeço do combo; `lutador_filme`, `golpes_lutador` e `clerigo_filme`) |
| `testes/SimShow` | Sala de simulação. Vitrine `sala` (filme dos menus) e `sala_tudo` (confere tudo; `sala_tudo1` a `4` em partes) |
| `testes/MineCheck` | Teste rápido das minas: 12 mapas de cada, gravar e reabrir, entrega e recompensas |
| `testes/MineShow` | Prévia das minas, da conversa às recompensas. Vitrines `mina` (cristais), `mina_gnoll` e `mina_fungo` |
| `testes/MasterShow` | Prévia do Pergaminho dos Três Mestres. Vitrine `mestres` |
| `testes/HeroShow` | Prévia dos heróis redesenhados. Vitrine `herois` |
| `testes/KnightShow` | Prévia do Necromante e do Doppelgänger. Vitrine `cavaleiro` |
| `testes/MapShow` | Prévia do menu dos andares. Vitrine `mapa` |
| `testes/GrassShow` | A Druida enxerga através do mato e as plantas não a prendem. Vitrine `mato` |
| `testes/SnareShow` | Prévia e conferência de quem prende o inimigo que encosta. Vitrine `prender` |
| `testes/SniperShow` | Prévia e conferência do Tiro Espiritual. Vitrine `atiradora` |
| `testes/PotionShow` | Prévia e conferência do Alquimista: beber e jogar as 12 poções. Vitrine `pocoes` |
| `testes/SpecialShow` | Prévia e conferência dos especiais. Vitrines `especial_FIGHTER`, `_ARCHER`, `_SPECTRAL`, `_SUMMONER`, `_WARRIOR`, `_ROGUE` e `_DRUID` |
| `testes/SpikeShow` | Prévia dos Espinhos de Lava. Vitrines `espinhos`, `elementos` (os 4 tipos) e `animais` (especiais da Metamorfa) |
| `testes/MetaShow` | Prévia da energia da Metamorfa (100% vira, desce a cada turno, 0% volta). Vitrine `energia` |
| `testes/StaffShow` | Prévia dos disparos do cajado. Vitrines `cajado` e `meteoro` |
| `testes/ExclusiveShow` | Prévia e conferência dos talentos de um personagem só. Vitrines `exclusivo_SPECTRAL` e `exclusivo_WARRIOR` |
| `testes/TextShow` | Fotos dos textos dos poderes, dos Ajustes, das árvores de talentos e das fichas dos talentos de um personagem só. Vitrine `textos` |
| `testes/PortalShow` | Prévia dos portais: entra em cada um e confere que sai pelo portal da vila seguinte. Vitrine `portais` |
| `testes/TownShow` | Prévia dos povoados. Vitrine `povoados` |
| `testes/WindShow` | Prévia do vento da Druida. Vitrine `vento` |

## O que é do James fora da pasta

| Onde | O que é |
|---|---|
| `levels/` | Cenários próprios (arquivos `*Level`). Especiais: `BossFloor` (arenas), `PovoadoLevel` (povoados), `Sanctum` (chefe final), `Bosque` (missão da Druida), `MiningLevel`, `GnollMiningLevel` e `FungiMiningLevel` (minas do Ferreiro) |
| `actors/hero/HeroClass.java`, `HeroSubClass.java`, `Talent.java` | Listas de personagens, subclasses e talentos |
| `actors/hero/spells/`, `actors/hero/abilities/cleric/`, `items/artifacts/HolyTome.java` | Clérigo do Shattered: não mexer |
| `items/trinkets/` | Bugigangas do Shattered 4.0 |
| `items/rings/RingOfLuck.java`, `RingOfSorcery.java` | Anéis novos; o de Feitiçaria também põe o custo mínimo de 1 nos poderes |
| `messages/Tr.java` | Textos próprios nos dois idiomas ([idiomas.md](idiomas.md)) |
| `ui/TitleBackground.java` | Fundo animado do título |
| `SPD-classes/.../ErrorLog.java` | Registro de erros (`erros.txt`) |
| `core/src/test/` | Testes de regra: tabela dos poderes, turnos, caminhos, graus, mods |
