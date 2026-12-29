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
- Prévia pronta na página, aba "Ataques por arma"; **ainda não está no jogo**, onde todas as armas usam o mesmo golpe. Espera o ok do James.
- **O que ele pediu:** um ataque para cada arma, com os dois braços; o corpo tem de girar ("não viram o corpo pra atacar"), nada de todo mundo dar estocada
  com o braço da frente; besta deitada, de lado, nunca em pé como arco; combos de 3, 4 e 5 golpes para todos, não só para a Duelista.
- `tools/visualizador/golpes.js`: 59 armas em 30 movimentos (`ESTILO`), de 5 a 9 quadros de 1/24 s (o golpe de hoje tem 7). `v` = giro do corpo (3 = de costas),
  `m` = mão direita (a que leva a arma), `t` = mão esquerda, `pe` = pés. `d` na arma = segura com as duas mãos.
- Combos: `LANCE` são os golpes curtos, `COMBO` diz os cinco de cada movimento; o último é sempre o mais forte. Combo de 5 inteiro: até 29 quadros (1,2 s).
- A arma é o desenho do próprio item girado na mão, só durante o golpe; parado, o herói continua de mão vazia (decisão de 23/12). Besta e estilingue são
  desenhados no código, nas cores do item, porque o ícone não serve de lado.
- Já existe combo no jogo: contador do Gladiador, especial Combo Triplo do Lutador e o golpe de sequência da Duelista (sai e luvas). Só o do Lutador mostra vários golpes.
- Para o jogo: fazer uma folha sem braços de cada herói (com o giro do corpo) e levar os golpes para lá. Falta o James escolher como o combo funciona no turno.

## Herói ou roupa nova
- Uma folha `james_hero_*.png` nova entra sozinha no modo "Desenho do jogo". Para o modo Esqueleto, precisa de uma entrada em `roupas.json`.
- Os ajustes de encaixe feitos na página ficam só no aparelho do James; ele copia o texto e manda na conversa.

## Falta
- Alquimista: a mão a mais do quadro 19 (ataque e conjurar) foi corrigida em 29/12 no branch, sem publicar; espera o ok do James.
