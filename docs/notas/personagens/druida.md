# Druida (personagem novo: é mulher; tomou a vaga do Elemental)

## Pronto
- **Amiga do mato** (James 26/12, publicado com o ok dele, cartão "Publicar agora"): em qualquer forma ela enxerga
  através do mato alto, e raiz ou planta nenhuma a prende, cega ou aleija (`Druid.plantFriend`): varinha de regeneração,
  plantas na água, nuvem de regeneração, ceguerva e punho de Yog. Teia, armadilha e gelo continuam prendendo; fogo, gelo e
  veneno das sementes continuam com o talento Amiga das Plantas. Vitrine `mato`; prévia /mnt/project-files/druida/mato/.
- **Especial: Enxame** (24/12, `BeeSwarm`): abelhas bem pequenas (pedido do James) ferroam por 5 turnos e passam ao próximo inimigo.
- Proposta das sementes (19/12): Claude Doc https://claude.ai/artifact/K8s9QMiiuSNYiS1W2MDtib
  (12 sementes do jogo, qual vira ataque, 4 sementes novas, crítica). Ainda sem resposta às decisões.
- **Estilingue** (`james/Slingshot.java`, desenho `james_slingshot.png`): aprovado por James em 20/12.
  Galho claro em Y, cipó verde no lugar do elástico, bolsinha de couro, cabo escuro. Atira pedrinhas
  (`james_pebble.png` = pedra de arremesso do jogo em outra cor) sem gastar munição. Por ora só no
  mercador viajante, para testar.

- **Boneco da Druida** (olhos verdes desde 20/12) (`sprites/chars/james_druid.png`, aprovado em 20/12, ainda sem uso no código):
  repintura da Duelista do Shattered. Cabelo comprido verde (um verde + mechas mais escuras), folhinha
  deitada no alto à esquerda (espelha sozinha ao virar), franja, orelha pontuda, pele clara. Roupa por
  armadura: sem armadura = só túnica verde; pano = + cinto; couro = + ombreira e braçadeira marrons;
  short marrom, joelho de fora, bota verde; armadura de classe = casca e folhas. Gerador em
  /mnt/project-files/druida/sprite/gerar_druida.py (âncora pelo alto do cabelo, não pelos olhos).

- **Classe da Druida, etapa 1** (PUBLICADA no main 21/12 com ok do James):
  `HeroClass.DRUID` no lugar do `ELEMENTAL` (o Elemental deixou de ser personagem). Kit em `james/Druid.java`:
  Foice Pequena (`Weapons.DruidSickle`, desenho da foice do Shattered, fraca), roupa de pano, estilingue
  na barra, 3 sementes (fogo, gelo, sol) e a bolsa de sementes normal do jogo (sempre, mesmo sem as bolsas
  do início; James 21/12: não é tesouro). Ela não tem tesouro. O estilingue tem ATIRAR (pedrinha), SEMENTE
  (semente ou pedra rúnica, `Slingshot.shootAmmo`, efeito na hora onde cai em `Slingshot.SeedShot`) e
  (James 23/12) não tem mais PODERES: é só munição. Pedrinha, semente e pedra rúnica voam menores, a 0,55 do tamanho (James 21/12; `Slingshot.SHOT_SCALE`, aplicado em `MissileSprite.reset`).
  Poderes por nível (Muro de Chamas, Nova de Gelo, Muralha de Pedra, Tempestade, Chuva de Meteoros): desde
  23/12 SÓ da subclasse Elemental, e cada um vai para a barra (`PowerShortcut`) quando o nível libera ou ao
  escolher a subclasse (`Druid.onChoose`); sem subclasse ou Metamorfa, nada (`Fists.unlocked`).
  Talentos próprios (abaixo; antes eram os de natureza da Caçadora). Mato alto: dobro de sementes e pedras rúnicas
  na metade dessa chance (`Druid.grass`). Subclasse Elemental feita na etapa 2; Metamorfa na etapa 3.
- **Formas da Elemental** aprovadas (21/12, "Perfeito"): boneco da Druida com as cores dos elementais do
  Shattered (fogo, gelo, ar, raio), cabelo/folha/olhos sempre verdes. Folhas `james_druid_<forma>.png` geradas
  por /mnt/project-files/druida/elemental/v2/gerar_folhas.py.
- **Subclasse Elemental, etapa 2** (PUBLICADA no main 22/12, bb50dc3, com ok do James; prévia druida_sementes_e_formas.gif): no código é o antigo `FROSTLORD`
  (texto trocado para Elemental). `james/ElementalForm.java`: ação COMER na semente (flor-de-fogo = fogo,
  muda-de-gelo = gelo, vinha-tempestuosa = ar, ceguerva = raio); 10 turnos, +tempo por semente igual, teto 30,
  outra semente troca e zera; rastro na casa que ela deixa (Fire, Freezing, ConfusionGas, Electricity);
  imune ao próprio elemento; desenho troca em `HeroClass.spritesheet()`. Talentos: Fome elemental (+3 turnos
  por ponto), Rastro vivo (+50% por ponto), Volta à terra (cura 5% por ponto ao sair). Metamorfa = antigo
  `FLAMELORD` (etapa 3, abaixo).
- **Subclasse Metamorfa, etapa 3** PUBLICADA no main 22/12 com ok do James ("Perfeito. Pode publicar", vídeo
  /mnt/project-files/druida/metamorfa/jogo/metamorfa_lento_v5.gif): `james/MetaForm.java`. Cada animal é um poder (49 lobo, 50 urso, 51 pássaro), desde 23/12 um botão
  na barra (`MetaForm.onTalent`; antes ficava no menu do estilingue), liberado por um ponto no talento do animal (SC_FLAMELORD_1..3, ícone = cabeça do animal).
  **Energia (James 25/12, no branch `claude/project-thread-gbnund`, espera a publicação única do final):** só vira animal com 100%;
  a energia desce a cada turno (barra cheia = 8 turnos, +2 por ponto extra, +1 por ponto de Instinto) e em 0% ela volta ao normal.
  Não há mais descanso. Escolhas do Claude, sem ok: golpe de animal não enche a barra; o especial gasta 50%; trocar de animal
  não custa nem renova; Instinto Selvagem = volta com 10% de energia por ponto. Vitrine `energia`. Lobo: velocidade x2, ataque até 20% mais rápido, chance de atordoar com pontos
  extras, mordida de frente. Urso (em pé): +armadura, +25% dano, empurra 1 casa, escudo ao virar, 3 cortes.
  Pássaro: voa, desvia x1,5+, 0,7 do dano, onda de vento; NÃO recua mais depois de bicar (James 22/12: animal
  nenhum sai da casa ao atacar). Como animal não usa
  estilingue nem planta sementes (o menu continua, para trocar). Arte = 2ª folha do Gemini encaixada
  (`james_meta_<animal>.png`, urso 24x24, lobo 25x21, pássaro 25x18; aprovada 22/12 "Aprovo"); quadros em
  `HeroSprite.metaForm()`. Gerador: /mnt/project-files/druida/metamorfa/gemini/encaixar.py. Números ainda sem
  ok explícito (ajustar na prévia). James 22/12 no 1º vídeo: **ataque parado** (o animal não pode parecer andar
  ao atacar: urso com as pernas do quadro parado, lobo morde só com a cabeça, quadro do lobo 29x21; gerador
  /mnt/project-files/druida/metamorfa/parado/parado.py), **pássaro na altura do morcego** (`MetaForm.BIRD_RAISE`)
  e **vídeo lento** para conferir o andar (vitrine `metamorfa`, câmera lenta 1/60, sem zoom, câmera parada,
  montar_lento.py). James 22/12: **usar todos os quadros da folha** e **passos visíveis no andar**: urso e lobo
  com 14 quadros = parado 0-2, anda 3-6 (pernas redesenhadas a partir do parado, no jeito do gnoll e do rato
  do Shattered; gerador /mnt/project-files/druida/metamorfa/andar/andar.py; pé no chão vai para trás e pé no ar
  para a frente, senão parece andar de costas), ataca 7-10 = o ataque ORIGINAL
  da folha dele (ele escolheu no card; o que o incomodava era sair da casa, não o desenho), morre 11-13;
  pássaro bate as asas 0-3 (10 quadros/s parado, 14 voando; James quer asas batendo bastante), ataca 4-6,
  morre 7-8 (e cai no chão); a vitrine termina cada animal com a morte. Mapa dos quadros: /mnt/project-files/druida/metamorfa/jogo/quadros_da_folha.png. Vitrine `druida` tem as cenas meta_lobo/urso/passaro e o menu
  druida_5_metamorfa; AutoTest confere "druida metamorfa".

- **Arte grande da tela de escolha** (`splashes/james_druid.jpg`, 800x450 como todas): feita pelo James no Gemini
  com o prompt da conversa (referências em /mnt/project-files/druida/splash/). PUBLICADA no main 22/12 (e7a9df7)
  com ok dele. No celular só aparece a faixa do meio (~200 px de largura): personagem sempre no centro.

- **Arte grande da tela de escolha:** `core/src/main/assets/splashes/james_druid.jpg`, feita pelo James no Gemini
  (22/12). Faltava o arquivo e o jogo fechava ao tocar nela; o AutoTest agora confere a arte de todas as classes.

- **Especiais das transformações, 23/12** PUBLICADOS no main 23/12 com ok do James (cartão "Aprovar e publicar"): um especial por forma, só naquela
  forma, só com energia 100% e dano alto (James). Sempre em linha reta da Druida ao inimigo, menos o raio, que cai do céu.
  Desenhos em `StaffFx.spikes` (0 fogo, 1 gelo, 2 ar, 3 raio); gravar com a vitrine `elementos`.
  Fogo = espinhos de lava (`LavaSpikes`, aprovado; já é o poder 54 (`Fists.LAVA`): forma de fogo, até 8 casas, nível 40, ícone emprestado do meteoro).
  Raio = `StaffFx.sky`: o raio amarelo do especial do cajado (`Lightning.nextPower = 2`) e, em 3 casas em volta, a faísca da eletricidade
  na água; James dispensou a prévia. Gelo = cone de névoa rente ao chão (`StaffFx.ice`: 5 casas, 36 graus),
  com as cores da imagem dele (branco, azul-claro, lilás), para não ficar igual à varinha. Já é o poder 55 (`Fists.ICE`) (`ElementalPowers.iceCone`):
  machuca (3/4 do dano do fogo) e congela por 6 turnos TODOS os inimigos dentro do cone; aprovado 23/12 ("Perfeito").
  Vento = `WindWaves`, recortado da folha do James (`tools/sprites/vento_james.png`):
  ondas em linha reta que crescem até o redemoinho no alvo. É o poder 56, `Fists.WIND` (Whirlwind / Redemoinho): forma de ar, energia 100%, até 8 casas,
  dano igual ao da lava em TODOS no caminho e em volta do redemoinho, uma vez cada; ícone emprestado do Chute Tornado. James 23/12
  gostou do desenho, mas o azul parecia água ou gelo e estava abaixo da casa: agora usa os brancos e cinzas da forma de ar e fica na linha
  dos pés do inimigo. Dano, trava da forma e energia conferidos na vitrine `vento`. Prévia /mnt/project-files/druida/efeitos/vento_branco_v2.gif;
  APROVADO por James 23/12 ("perfeito, tá tudo certo").
  Raio = poder 57, `Fists.BOLT` (`ElementalPowers.skyBolt`): até 8 casas, 3/4 do dano do fogo e paralisia em 3 casas, chão eletrificado 3 turnos.
  Metamorfa (ideias que ele aprovou): lobo uiva (feito em `AnimalPowers.howl`: já lobo e com 50% de energia, tocar de novo no botão;
  James pediu igual ao pergaminho, com dano e pavor: clarão vermelho, metade do dano do fogo e pavor em todo inimigo à vista, que some do andar; aprovado 23/12), urso bate os DOIS braços no chão ao mesmo tempo, com o
  tremor de um chefe do jogo original (`AnimalPowers.slam`, tremor do DM-300, quadros 14 e 15 de `tools/make_urso_pancada.py`), pássaro mergulha em linha
  reta (`AnimalPowers.dive`: até 8 casas, dano cheio do fogo em todos no caminho, pousa depois do último).
  Falta: ícones próprios (hoje emprestados) e o James dizer se os danos estão bons jogando.
  Ele recusou: trocar só a cor do mesmo efeito, raio desenhado à mão, cristais retos.

## Decisões do James (20-21/12)
- Subclasses: **Metamorfa** (vira lobo, urso, pássaro; design em `druida-metamorfa.md`, números sem ok)
  e **Elemental** (come semente do elemento: 10 turnos, +tempo por semente, teto 30; rastro de 2 turnos
  onde pisa; outra semente troca a forma e zera). A Enxertadora saiu.
- Aprovados: foice pequena, pedras rúnicas no estilingue, mais sementes e runas só para ela (runas menos).

- **Estilingue, 22/12** (PUBLICADO 22/12 junto com os talentos, 1d99a2b): a janela de
  escolher semente abre direto na bolsa de sementes (`preferredBag` em `Druid.pickAmmo`; antes abria na mochila,
  com a bolsa apagada, e parecia que o estilingue não deixava escolher). Pedrinha e semente que caem no chão
  disparam a armadilha dali, até a escondida (`Slingshot.hitTrap`; a pedra rúnica já fazia isso). Vitrine
  `estilingue` (janela + cena armadilha); prévia /mnt/project-files/druida/estilingue_armadilha.gif.
- **Menu do estilingue, 22/12** (PUBLICADO 22/12 com ok do James, "Perfeito" na prévia estilingue_menu.png): James não queria a
  bolsa inteira. Agora, para a Druida, TOCAR no estilingue abre um menuzinho dele (`james/WndSlingshot.java`, no
  molde da bolsa rápida do Shattered, logo acima da barra): pedrinha primeiro, depois sementes e pedras rúnicas.
  Toque escolhe e pede o alvo; segurar mostra o que a munição faz. Quem não é Druida continua atirando direto.
  Segurar o botão da barra é do jogo (troca o que fica no botão), não do estilingue.
- **Estilingue só munição e poderes só da Elemental, 23/12** (PUBLICADO 23/12 com o ok do James: "Perfeito. Pode ser
  assim por enquanto, até eu pensar em uma outra coisa"; prévia /mnt/project-files/druida/estilingue/so_municao.png). James (voz): "os
  poderes... deixar só pro elemental"; "deixa o estilingue só para pedras, runas e sementes". Tirado o PODERES
  do estilingue (e o `WndPowers` da Druida). Os 5 poderes por nível só para a Elemental, como botões na barra;
  os animais da Metamorfa viram botões na barra no primeiro ponto do talento. O botão do poder da Druida não
  tem REMOVER (não há menu para trazer de volta). Textos das subclasses atualizados.

- **Estilingue como o Livro Sagrado, dano triplo e forja, 22/12** (PUBLICADO 22/12 com o ok do James, "Aprovo";
  prévia /mnt/project-files/druida/estilingue/video_livro.gif). James: "o
  menuzinho tem que ter as mesmas funções do livro sagrado"; "ataque rápido" = o botão de ação do canto direito,
  não um botão da barra. `WndSlingshot` no molde de `WndClericSpells`/`WndPowers`: título, botão "i" (modo que
  mostra o que cada munição faz), uma linha para a pedrinha, depois sementes e pedras rúnicas (5 por linha).
  Toque atira (mira no último alvo pelo botão do estilingue na barra); segurar põe a munição no botão de ação
  (`SlingQuick`, buff que guarda a classe da munição; segurar de novo tira; some quando a munição acaba; devolve
  o botão ao poder do `PowerCore` e vice-versa). Um toque no botão de ação mira sozinho (último alvo ou inimigo
  mais perto no alcance). Dano (James: "o estilingue é que dá força", "pode ser triplicado", "sementes, runas e
  pedras, todas muito mais dano"): base = pedra de arremesso com a mão (2 a 5, + nível do herói e melhorias,
  com grau) mais a força de sobra (como pedra jogada, exigência 9), tudo vezes `Slingshot.force` = 3 com 10
  de força, +0,2 por ponto acima (desde 24/12: 2 e +0,1, para nivelar os personagens). Vale para
  a pedrinha, a semente e a pedra rúnica (`Slingshot.impact`, `RuneShot`, `Runestone.land`); com a mão a semente
  e a runa não machucam. O estilingue tem grau na forja (`Rarity.magic`, sem texto de carga). A ideia anterior
  (semente ganhando botão na barra) foi tirada.

- **Talentos próprios, 22/12** (James: "eu vou querer esses 9 talentos"; PUBLICADO 22/12, 1d99a2b,
  com o ok dele no cartão "Publicar agora"). Faixa 1: Pedra na Testa (pedrinha em inimigo dormindo ou que não a viu: parado 1/2 turnos),
  Colheita da Foice (inimigo morto pela foice: semente 15/30%), Chá de Ervas (comer: +3/+6 de vida e mato alto
  em volta; +2: 30% de semente no mato), Amiga das Plantas (8 turnos depois de atirar semente: fogo, gelo e
  veneno pela metade / nada; usa resistência e imunidade de buff). Faixa 2: Semente Dupla (15/30% a semente
  volta), Seiva para os Poderes (pedrinha que acerta: +3/+6 de energia), Raízes que Prendem (semente em
  inimigo: preso 1/2 turnos), Faro de Armadilha (andando acha escondidas a 2/4 casas). Faixa 3: Jardim Vivo
  (3 pontos: mato alto onde a semente cai / em volta / +20% de esquiva em grama ou mato; o "dentro do mato
  alto" virou "em cima de grama ou mato" porque o mato alto vira grama quando ela pisa). Código em
  `james/DruidTalents.java`; ícones `tools/make_druida_icons.py` (estilo dos talentos da Caçadora, sprites
  reais). Vitrine `talentos` (tela de talentos + uma cena com os efeitos). Faixa 3 da Elemental
  (SC_FROSTLORD_1..3) com ícones próprios desde 22/12 (James pediu: antes eram os punhos do Lutador):
  prato com semente de fogo, rastro dos 4 elementos com a seta do Poder Elemental, Druida com a cruz de cura.

- **Faixa 4 e o Bosque Escondido, 22/12** PUBLICADO no main 22/12 com ok do James (cartão
  "Publicar agora", vídeo /mnt/project-files/druida/bosque/video_bosque.gif). James: a faixa 4 é **passiva como as outras faixas, sem botão**; a transformação é da faixa 3
  (Elemental come semente, Metamorfa usa o botão do animal). Talentos aprovados no cartão "Fazer assim", 4 pontos cada:
  Elemental = Coração de Fogo (15%/ponto de pôr fogo), de Gelo (quem bate de perto fica gelado 1+pontos turnos; +3/+4
  15/30% de congelar), do Vento (+10% de esquiva/ponto e 15%/ponto de empurrar 1 casa), do Raio (o golpe pula para
  outro inimigo a 2 casas com 25%/ponto do dano); Metamorfa = Alma do Lobo (sangra 15%/ponto do dano da mordida),
  do Urso (cura 10%/ponto do dano), do Falcão (10%/ponto de cegar 3 turnos), Instinto Selvagem (23/12, PUBLICADO com ok do James: sem energia para virar bicho;
  cada ponto dá +1 turno de forma de animal e, desde 25/12, +10% de energia ao voltar ao normal). Código em `DruidTalents` (onFormHit, onFormDefend, instinct*), ícones em
  `tools/make_druida_icons.py` (a Druida na forma do elemento + coração; os bichos da faixa 3 + marca).
  A faixa 4 da Druida abre só pela **Semente Ancestral** (`Hero.tier4Open`, `james/Grove.java`); a coroa do 4º
  chefe não serve para ela (vira uma faixa só da coroa, ainda sem desenho; James: "depois a gente vê"). Em mapa
  de mod sem o bosque, a coroa abre a faixa 4 direto. A Druida não tem mais habilidade de armadura (lista vazia).
  Missão: **Anciã do Bosque** em Camulodun (letra `A` no mapa do povoado, só para a Druida) → passagem de raízes
  (brecha com mato alto do andar, não porta) numa parede do 4º andar da Cidade (andar 82) → fase à parte `Bosque` (`levels/Bosque.java`, tileset da
  floresta, entrada no dungeon.json, profundidade 19, aranhas) → jogar 3 sementes DIFERENTES nas 3 covas: brotam
  mudas (vida = 2x a da Druida, mordida tira metade); 1 aranha no turno 0, 1 no 3 e 2 no 6 vão comê-las; 10 turnos com as 3 vivas = Semente
  Ancestral no centro; muda morta = recomeça. A escada da clareira volta para a passagem. Vitrine `bosque`
  (`james/testes/GroveShow.java`, a Druida mata com um golpe para caber no vídeo).

- **Transformação da Elemental, 23/12** (PUBLICADA no main 23/12 com o ok do James, "Pode publicar"; prévia
  /mnt/project-files/druida/efeitos/formas_4_elementos_v2.gif): `james/FormFx.java`, chamado por `ElementalForm.eat`
  quando ela entra numa forma nova (não quando só soma tempo). Fogo = linha de chama subindo pelo corpo (aprovado);
  gelo = pontas de cristal dos ombros e costas + meia-lua no chão; ar = fitas em espiral (ainda fracas, a refazer);
  raio = arcos que pulam pelo contorno e descarga do alto. Cenas de forma da vitrine `druida` com câmera parada.
  Falta: deixar o ar mais forte e conferir o gelo para não parecer o fogo (sem copiar o fogo).

## Preferências do James
- Ataque principal: **arremessar sementes** (tipo o Pop Green do Usopp): o efeito acontece onde a semente
  cai, na hora, sem esperar crescer. Transformação em animal fica para depois.
- Alcance **curto**, 5 a 10 casas, crescendo com a força (não é como a varinha). No estilingue:
  5 casas com 10 de força, +1 por ponto, até 10.
- Não pisar no Invocador (nada de aliados). As pedras já existem: só mudar a cor.
- Arte: James só aprova olhando. Mandar sempre a prévia **ampliada** (o celular borra a de 16 px).
  Desenho feito à mão pixel a pixel a partir da referência dele deu certo; prompts do Gemini não.

## Forma de grama no lugar da de raio (James aprovou e foi publicada em 26/12)
- James: "Não quero mais o elemental de raio, vamos trocar por de pedra ou grama"; pediu para medir e escolheu **Grama** no cartão.
  O que as linhas acima dizem da forma de raio (ceguerva, Raio do Céu, Coração do Raio) não vale mais.
- Semente: grama-solar. Rastro: `Thorns` (prende e arranha, 2 turnos). Especial: Espinheiro (`Fists.THICKET`, 57,
  `ElementalPowers.thicket`): até 8 casas, 3/4 do dano do fogo e preso 6 turnos em 3 casas, chão vira grama baixa.
  Coração da Grama (o talento continua `DR_HEART_STORM` no código, porque é gravado): cura 5% do dano por ponto.
- Arte: `tools/make_druida_grama.py` (verdes da grama-solar, vinhas da Druida e Rot Lasher); efeitos em `GrassFx` e `FormFx.climber`.
- Vitrine `grama` (vira, anda, prende um rato) e `elementos` (especial). Vídeo /mnt/project-files/druida/pedra_ou_grama/forma_de_grama.gif.
- Medida que decidiu (vitrine `equilibrio` com `JAMES_FORMAS=1 JAMES_DEFESA=1 JAMES_ESPECIAL=0`), nível 50, dano / vida perdida por
  turno: raio 116/55, grama 81/37, pedra 69/46, gelo 61/42, ar 55/68, fogo 41/108.

## Guardião do Bosque (pedido do James em 28/12, aprovado por ele em 28/12 ("Perfeito"), em branch, para a próxima versão)
- James mandou o vídeo de um golem de pedra com uma árvore nas costas: "Quero fazer esse inimigo para a druida na fase
  especial de 4 tier" e "Use as mesmas animações do Golem que mandei".
- 28/12, vendo a 1ª versão: "Coloque mais detalhes no personagem pode fazer igual e mude as cores, deixe mais sombrio".
- 28/12, vendo a 2ª: os pés não se mexiam e "não tá literalmente copiando"; "já é um desenho que eu mandei a IA fazer (...) o desenho é
  meu". Então a arte agora é o **recorte do vídeo dele, ponto por ponto**, todos os quadros dos cinco movimentos, a 20 por segundo;
  só as cores mudam (`tools/make_golem_bosque.py`, folha `james_golem_bosque.png`, 188 quadros de 98x64). A queda é nossa.
- 28/12: "eu não quero ataque de laser". Ele bate no chão e sobem **espinhos de lava** (os da Druida de fogo, `LavaSpikes`);
  vinhas até uma área (saíram depois, veja abaixo); **3 fases diferentes**.
- `james/GroveGuardian.java`. Quando as mudas aguentam os 10 turnos, as aranhas somem e ele acorda no círculo; a Semente
  Ancestral agora cai dele.
- 28/12, vendo a 3ª: não gostou das vinhas ("descartar"; tinha pensado numa onda em cone). No lugar delas, **o especial do urso** da
  Metamorfa, "aumentasse um pouco mais a escala". Gostou muito dos espinhos de lava: a mesma animação, mas "muda um pouco mais as
  características deles, para não ser literalmente o mesmo ataque".
- Escolhas do Claude: fases aos 66% e 33% da vida. 1, pedra: esmaga em volta (1,3x) e o tremor do urso (`AnimalPowers.quake`, 1x, empurra
  2 casas e atordoa 1 turno): perto, em volta até 3 casas (o do urso vai até 2; na última volta só empurra, com metade do dano); longe, em
  cone até 6 casas. 2, lava: duas fileiras de presas curvadas, mais altas, pedra preta e lava vermelha (`LavaSpikes` com golem = true),
  1,2x, e o chão fica em brasa por 3 turnos (`HotStone`). 3, fúria: lava em três direções, e também logo atrás do tremor, sem descanso.
  O tremor avisa dois turnos antes, os outros golpes um; as pedras do círculo seguram tudo. O brilho do rosto virou a mudança de fase.
- Força: 210 de vida e dano 15 a 25 na base (uns 790 de vida no andar 82); os golpes marcados crescem por andar (`Scaling.damage`),
  porque a armadura desconta. Um passo leva 0,6 s, o ritmo do vídeo.
- Medido com 8 Druidas guardadas do andar 79, vida cheia, só golpe comum e sem poção, 16 lutas: 15 vitórias. Menor vida no meio:
  uns 27% desviando e uns 9% sem desviar; a única morte foi de quem não desviava.
- Vitrine `guardiao` (`testes/GuardianShow`; `JAMES_MEDIR` mede com herói guardado). Vídeo e gerador do vídeo em
  /mnt/project-files/druida/golem/.

## Falta
- Bosque Escondido: ajustar ondas e vida das mudas se o James achar difícil ou fácil jogando de verdade.
- Faixa da coroa (talentos próprios da coroa do 4º chefe) e faixas 5 e 6 virarem Lendária e Divina: James vê depois.
- Faixa 4 por subclasse para as outras classes: depois (James: "foca só na druida por enquanto").

## Colheita da Foice
- Vale para qualquer foice (pequena, comum, de guerra, vampírica): pedido do James, publicado 24/12.
  Foice nova entra em `DruidTalents.scythe`.
- Forja Épica/Lendária: foices fazem sangrar; roubar vida é só da Foice Vampírica (James, 25/12).
