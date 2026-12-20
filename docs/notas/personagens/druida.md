# Druida (personagem novo: é mulher; ainda não existe no código)

## Pronto
- Proposta das sementes (19/12): Claude Doc https://claude.ai/artifact/K8s9QMiiuSNYiS1W2MDtib
  (12 sementes do jogo, qual vira ataque, 4 sementes novas, crítica). Ainda sem resposta às decisões.
- **Estilingue** (`james/Slingshot.java`, desenho `james_slingshot.png`): aprovado por James em 20/12.
  Galho claro em Y, cipó verde no lugar do elástico, bolsinha de couro, cabo escuro. Atira pedrinhas
  (`james_pebble.png` = pedra de arremesso do jogo em outra cor) sem gastar munição. Por ora só no
  mercador viajante, para testar.

- **Boneco da Druida** (`sprites/chars/james_druid.png`, aprovado em 20/12, ainda sem uso no código):
  repintura da Duelista do Shattered. Cabelo comprido verde (um verde + mechas mais escuras), folhinha
  deitada no alto à esquerda (espelha sozinha ao virar), franja, orelha pontuda, pele clara. Roupa por
  armadura: sem armadura = só túnica verde; pano = + cinto; couro = + ombreira e braçadeira marrons;
  short marrom, joelho de fora, bota verde; armadura de classe = casca e folhas. Gerador em
  /mnt/project-files/druida/sprite/gerar_druida.py (âncora pelo alto do cabelo, não pelos olhos).

## Preferências do James
- Ataque principal: **arremessar sementes** (tipo o Pop Green do Usopp): o efeito acontece onde a semente
  cai, na hora, sem esperar crescer. Transformação em animal fica para depois.
- Alcance **curto**, 5 a 10 casas, crescendo com a força (não é como a varinha). No estilingue:
  5 casas com 10 de força, +1 por ponto, até 10.
- Não pisar no Invocador (nada de aliados). As pedras já existem: só mudar a cor.
- Mato alto mais generoso (sementes, pedras e fruta). Recomendado só para o Druida; aguarda resposta.
- Arte: James só aprova olhando. Mandar sempre a prévia **ampliada** (o celular borra a de 16 px).
  Desenho feito à mão pixel a pixel a partir da referência dele deu certo; prompts do Gemini não.

## Metamorfa (subclasse)
- Design dos animais (Lobo, Urso, Pássaro) em [druida-metamorfa.md](druida-metamorfa.md). Sem código.

## Falta
- Criar a classe do Druida, atirar sementes pelo estilingue, mato mais generoso, decisões da proposta.
