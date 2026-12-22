# Druida (personagem novo: é mulher; tomou a vaga do Elemental)

## Pronto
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
  PODERES (menu, botão de cima = atirar semente). Pedrinha, semente e pedra rúnica voam menores, a 0,55 do tamanho (James 21/12; `Slingshot.SHOT_SCALE`, aplicado em `MissileSprite.reset`).
  Poderes por nível: Muro de Chamas, Nova de Gelo, Muralha de Pedra, Tempestade, Chuva de Meteoros.
  Talentos faixas 1 e 2 = os de natureza da Caçadora. Mato alto: dobro de sementes e pedras rúnicas
  na metade dessa chance (`Druid.grass`). Subclasses ainda são as antigas do Elemental (etapa 2).
- **Formas da Elemental** aprovadas (21/12, "Perfeito"): boneco da Druida com as cores dos elementais do
  Shattered (fogo, gelo, ar, raio), cabelo/folha/olhos sempre verdes. Folhas `james_druid_<forma>.png` geradas
  por /mnt/project-files/druida/elemental/v2/gerar_folhas.py.
- **Subclasse Elemental, etapa 2** (21/12, branch, aguarda prévia/ok): no código é o antigo `FROSTLORD`
  (texto trocado para Elemental). `james/ElementalForm.java`: ação COMER na semente (flor-de-fogo = fogo,
  muda-de-gelo = gelo, vinha-tempestuosa = ar, ceguerva = raio); 10 turnos, +tempo por semente igual, teto 30,
  outra semente troca e zera; rastro na casa que ela deixa (Fire, Freezing, ConfusionGas, Electricity);
  imune ao próprio elemento; desenho troca em `HeroClass.spritesheet()`. Talentos: Fome elemental (+3 turnos
  por ponto), Rastro vivo (+50% por ponto), Volta à terra (cura 5% por ponto ao sair). Metamorfa = antigo
  `FLAMELORD`, ainda sem fazer.

- **Arte grande da tela de escolha:** `core/src/main/assets/splashes/james_druid.jpg`, feita pelo James no Gemini
  (22/12). Faltava o arquivo e o jogo fechava ao tocar nela; o AutoTest agora confere a arte de todas as classes.

## Decisões do James (20-21/12)
- Subclasses: **Metamorfa** (vira lobo, urso, pássaro; design em `druida-metamorfa.md`, números sem ok)
  e **Elemental** (come semente do elemento: 10 turnos, +tempo por semente, teto 30; rastro de 2 turnos
  onde pisa; outra semente troca a forma e zera). A Enxertadora saiu.
- Aprovados: foice pequena, pedras rúnicas no estilingue, mais sementes e runas só para ela (runas menos).

## Preferências do James
- Ataque principal: **arremessar sementes** (tipo o Pop Green do Usopp): o efeito acontece onde a semente
  cai, na hora, sem esperar crescer. Transformação em animal fica para depois.
- Alcance **curto**, 5 a 10 casas, crescendo com a força (não é como a varinha). No estilingue:
  5 casas com 10 de força, +1 por ponto, até 10.
- Não pisar no Invocador (nada de aliados). As pedras já existem: só mudar a cor.
- Arte: James só aprova olhando. Mandar sempre a prévia **ampliada** (o celular borra a de 16 px).
  Desenho feito à mão pixel a pixel a partir da referência dele deu certo; prompts do Gemini não.

## Falta
- Prévia e ok da etapa 1 para publicar.
- Etapa 2: subclasses Elemental (formas e rastro) e Metamorfa (números e arte dos animais).
