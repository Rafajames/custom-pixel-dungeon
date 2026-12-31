# Visualizador de animações dos heróis

Pedido do James (29/12): página com botões para ver todos os heróis no mesmo movimento, trocar roupa e achar erros fora do jogo.

## Pronto (espera a opinião do James)
- Página à parte, abre no celular. Não entra no app. Arquivos em `tools/visualizador/`:
  `esqueleto.js` (peças, poses, busca de erros), `golpes.js` (ataque de cada arma), `roupas.json` (cada herói cortado em peças), `modelo.html` (a tela), `monta.py` (junta tudo).
- Refazer depois de mudar uma folha: `python3 tools/visualizador/monta.py saida.html` e publicar de novo na mesma página.
- As peças andam de ponto em ponto, sem girar solto, para não borrar. O esqueleto refaz as folhas do jogo sem diferença em 14 dos 15
  desenhos. O Alquimista é aproximado, porque a folha dele veio pronta. A caveira da morte não tem peças.
- O jogo já tem: parado, correr, atacar, pular, conjurar, usar item, ler, morrer. Só no visualizador: andar, rolar, escalar, atirar, defender.

## Ataques por arma e combos (James, 29/12)
- **No jogo a partir da 1.13.** James (16:01): "Gostei de tudo", diminuir um pouco as armas que fazem sentido e "já pode salvar aí já pra gente implementar. Eu já vou querer usar".
- **Combo: um golpe por turno**, dano igual. Atacar de novo com a mesma arma, da mesma casa e sem parar mais de 4 turnos passa ao golpe seguinte (cinco no total);
  andar ou trocar de arma recomeça. O James não escolheu entre as opções; foi a recomendada pelo Claude.
- **Como está feito:** `node tools/visualizador/exporta.js PAGINA.html` grava os golpes da página em `core/src/main/assets/strikes/` (uma folha por herói e um arquivo por arma);
  `james/Strike` lê e desenha no lugar do herói, e `HeroSprite` conta o dano na hora em que a arma encosta. Mudou um golpe ou a folha de um herói: rodar `monta.py` e `exporta.js` de novo.
  Arma sem arquivo, Metamorfa em forma de bicho e tiro carregado da Caçadora usam o movimento antigo. `Strike.ON = false` desliga tudo.
- **Tamanho das armas:** `LAMINA` e `CABO` em `golpes.js` dizem quantos pontos saem do comprimento (só na mão; o ícone não muda).
- **Conferir:** vitrine `golpes` (filme) e `golpes_tudo1` a `3` (cada arma e cada herói). O puxão da corrente só existe na página.
- **O que ele pediu:** um ataque para cada arma, com os dois braços; o corpo tem de girar ("não viram o corpo pra atacar"), nada de todo mundo dar estocada
  com o braço da frente; besta deitada, de lado, nunca em pé como arco; combos de 3, 4 e 5 golpes para todos, não só para a Duelista.
- James (15:50): "gostei de tudo", mas "tá repetindo muito"; martelo e marreta mais pesados, começando de cima, batendo no inimigo e no chão;
  "pesquisar mais referências". Refeito: cada família tem golpes e final próprios (martelo, marreta, machados, picareta, clava, porrete, foice, bastão, arremessos...).
- `tools/visualizador/golpes.js`: 59 armas, `ESTILO` = golpe simples (5 a 15 quadros de 1/24 s; o de hoje tem 7; o martelo é o mais lento, 0,6 s).
  `v` = giro do corpo (3 = de costas), `m` = mão direita (a que leva a arma), `t` = mão esquerda, `pe` = pés. `d` na arma = segura com as duas mãos.
- Combos: `LANCE` são os golpes curtos, `COMBO` diz os cinco de cada movimento; o último é sempre o mais forte. Combo de 5 inteiro: até 60 quadros (2,5 s, martelo),
  por isso no jogo o melhor é um golpe por turno.
- Referências: [peso e tempo dos golpes em pixel art](https://www.slynyrd.com/blog/2025/5/23/pixelblog-56-top-down-character-attack-animation) (martelo com o dobro do tempo da espada,
  volta depois de bater no chão, tela treme), [golpes à mão](https://slynyrd.com/blog/2018/9/8/pixelblog-9-melee-attacks), [martelo do Monster Hunter](https://www.icy-veins.com/monster-hunter-wilds/hammer-guide)
  (pancada de cima, golpe subindo, giro, pancada final), [cortes de espada longa](https://thearma.org/essays/mastercuts.html), [bastão](https://www.karatemart.com/blog/bo-staff-techniques-for-beginners).
  Machado, foice, mangual, chicote e arremessos: sem página lida, feitos pelo uso comum da arma.
- A arma é o desenho do próprio item girado na mão, só durante o golpe; parado, o herói continua de mão vazia (decisão de 23/12). Besta e estilingue são
  desenhados no código, nas cores do item, porque o ícone não serve de lado.
- Já existe combo no jogo: contador do Gladiador, especial Combo Triplo do Lutador e o golpe de sequência da Duelista (sai e luvas). Só o do Lutador mostra vários golpes.

## Lutador, Pugilista e Mestre Marcial (James, 29/12: "tem uns ataques que não tá fazendo tanto sentido"; publicado na 1.14)
- O que estava errado: o gancho e o cruzado tinham rastro de espada, longe da mão; guarda na cintura; as subclasses lutavam igual; o sai era segurado como espada.
- `ESCOLA` em `golpes.js`: sem subclasse = briga (jab, direto, joelhada, cruzado, gancho); Pugilista = boxe (jab duplo, corpo, cruzado, por cima, nocaute pulando);
  Mestre Marcial = palma, chute de frente, costas da mão girando, chute alto, voadora. Vale para mãos vazias, luvas, sai e manopla (`Strike.hand`). Na manopla, a briga bate com
  os dois punhos e termina no chão. Os outros heróis com luvas continuam com os golpes antigos.
- Campos novos do quadro: `tr` (rastro que sai da mão ou do pé), `cm`/`ct` (cotovelos), pé com altura e joelho (chute). O Combo Triplo mostra os golpes 1, 2 e 5 da subclasse (`Strike.show`).
- Vídeo: `/mnt/project-files/visualizador/lutador_golpes.mp4`; vitrines `lutador_filme` e `golpes_lutador` (confere).
- Referências: [os seis socos do boxe](https://blog.joinfightcamp.com/training/six-6-basic-boxing-punches/), [socos e chutes em pixel art](https://www.slynyrd.com/blog/2024/11/25/pixelblog-53-punches-and-kicks)
  (carga curta, quadro do contato mais longo), [golpes do karatê](https://web.mit.edu/isshinryu/www/charts.html).

## Clérigo (James, 29/12: "ele vai ter essas mesmas coisas, né?"; publicado na 1.14)
- Golpes e combos iguais aos dos outros e presença no visualizador, com o desenho do Shattered: `monta.py` recorta as peças da folha original (12x15), armadura por armadura. Parado, andando
  e no resto ele não mudou. Vídeo: `/mnt/project-files/visualizador/clerigo_golpes.mp4`; vitrine `clerigo_filme`.

## Herói ou roupa nova
- Uma folha `james_hero_*.png` nova entra sozinha no modo "Desenho do jogo". Para o modo Esqueleto, precisa de uma entrada em `roupas.json`.
- Os ajustes de encaixe feitos na página ficam só no aparelho do James; ele copia o texto e manda na conversa.

## Falta
- Alquimista: a mão a mais do quadro 19 (ataque e conjurar) foi corrigida em 29/12 e vai junto na 1.13.

## Lutador detalhado (teste, 29/12, fora do jogo)
- O James quer ver os personagens com mais detalhes ("64 por 64") e gerou a folha no Gemini: 24 poses de luta. Na folha que voltou o
  boneco tem uns 93 pontos de altura (6 por ponto do jogo).
- `tools/visualizador/grande/`: `recorta.py` (limpa a folha), `lutador.png`, `grande.js` (golpes). Aba "Lutador detalhado" no visualizador.
- No jogo: `james/BigArt.java`, `ON = false`; só a vitrine `grande_filme` liga. Falta para valer: corrida com a outra perna, cores por
  armadura, arma na mão, retratos e menus, e decidir se os outros heróis e os inimigos também mudam (hoje só ele destoa).
- **James (29/12, 17:12):** gostou da animação, mas o detalhado fica "desconexo" do resto do jogo. Quer um meio-termo nos personagens: 30 pixels de
  altura, 2 por ponto do jogo. Prompt e anexos em `/mnt/project-files/personagens-folhas/meio-termo/`; esperando a folha dos 12 parados.
- **James (29/12, 17:44):** aprovou o meio-termo, mas recusou o rosto com cabeça maior ("não tá condizente"). A cabeça fica no tamanho da folha
  dele reduzida. Folha com as 24 poses e prompt para o Gemini detalhar o rosto: .
- **PAUSADO (31/12):** o James deixou o redesenho para depois. Os golpes da 1.14 ficam como estão. Folhas e prompts nas pastas acima e em `/mnt/project-files/lutador/armaduras/`.
