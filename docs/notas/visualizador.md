# Visualizador de animações dos heróis

Pedido do James (29/12): página com botões para ver todos os heróis no mesmo movimento, trocar roupa e achar erros fora do jogo.

## Pronto (espera a opinião do James)
- Página à parte, abre no celular. Não entra no app. Arquivos em `tools/visualizador/`:
  `esqueleto.js` (peças, poses, busca de erros), `golpes.js` (ataque de cada arma), `roupas.json` (cada herói cortado em peças), `modelo.html` (a tela), `monta.py` (junta tudo).
- Refazer depois de mudar uma folha: `python3 tools/visualizador/monta.py saida.html` e publicar de novo na mesma página.
- As peças andam de ponto em ponto, sem girar solto, para não borrar. O esqueleto refaz as folhas do jogo sem diferença em 14 dos 15
  desenhos. O Alquimista é aproximado, porque a folha dele veio pronta. A caveira da morte não tem peças.
- O jogo já tem: parado, correr, atacar, pular, conjurar, usar item, ler, morrer. Só no visualizador: andar, rolar, escalar, atirar, defender.

## Ataques por arma (James, 29/12: "animações de ataques para cada arma", "vai usar os dois braços")
- Prévia pronta na página, aba "Ataques por arma"; **ainda não está no jogo**, onde todas as armas usam o mesmo golpe. Espera o ok do James.
- `tools/visualizador/golpes.js`: 59 armas em 30 movimentos (`ESTILO`), de 5 a 9 quadros de 1/24 s (o golpe de hoje tem 7). `d` = segura com as duas mãos.
- A arma é o desenho do próprio item girado na mão, só durante o golpe; parado, o herói continua de mão vazia (decisão de 23/12).
- O corpo entra sem os braços e o golpe desenha os dois. Para o jogo: fazer uma folha sem braços de cada herói e levar os golpes para lá.
- Escolhas do Claude, a confirmar: arma só aparece no golpe; o Cajado do Mago fica com o movimento da 1.10.

## Herói ou roupa nova
- Uma folha `james_hero_*.png` nova entra sozinha no modo "Desenho do jogo". Para o modo Esqueleto, precisa de uma entrada em `roupas.json`.
- Os ajustes de encaixe feitos na página ficam só no aparelho do James; ele copia o texto e manda na conversa.

## Falta
- Alquimista: a mão a mais do quadro 19 (ataque e conjurar) foi corrigida em 29/12 no branch, sem publicar; espera o ok do James.
