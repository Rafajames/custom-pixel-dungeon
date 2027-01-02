# Heróis detalhados (os 12)

## Pronto (no branch `claude/project-thread-jxzq6i`, espera o ok do James para publicar)
- Os 12 heróis e as 4 formas da Druida com o dobro de pontos (32x30) no mesmo tamanho do mundo (16x15), em 3/4, nas 8 armaduras.
  O Clérigo entrou junto: James viu os 12 no desenho novo e pediu "implementar já no jogo" (2/1/2027).
- Golpes de todas as armas com o desenho normal do item, no mesmo tempo e combo de antes. Dano e regras não mudaram.
- **Voltar aos antigos:** `HeroArt.FINE = false`. As folhas `james_hero_*.png` e `strikes/*.png` e `*.bin` antigas continuam no jogo; não apagar.

## Como está feito
- `python3 tools/herois/gera.py` refaz tudo (6 segundos): folhas em `sprites/chars/detalhe/`, golpes em `strikes/detalhe/`.
  `dados.json` tem as cores, as cabeças e os troncos; `corpo.py` o corpo parado e andando; `golpes.py` os golpes; `fonte.js` lê
  os tempos e combos de `tools/visualizador/golpes.js`. Mudou um golpe lá: rodar `gera.py` também.
- No jogo: `HeroArt`, `HD`, `Strike` (cinco camadas, com a cabeça por cima do braço de trás), `MageCast`.
- A página do visualizador ainda mostra os desenhos antigos.
- **Conferir:** vitrines `herois`, `golpes`, `golpes_tudo1` a `3`, `golpe` (Mago) e `copia`.

## O que o James prefere
- Andar com o braço inteiro mexendo (ombro, cotovelo e tronco juntos), corpo em 3/4, cabeça menor.
- Braços finos, arma com o desenho normal do jogo, capuz e roupa mudando com a armadura.
- Olhos pequenos (2 pontos: escuro em cima, cor do olho embaixo, letras `k` e `0`), que combinem com o cabelo: Caçadora loira de olhos azuis (2/1, "Perfeito").
  O Espectral fica com o olho azul maior, pedido dele.
- Espectral careca, cinza claro, olhos azuis, chapéu cônico e cachecol mais escuro que o casaco.
- Não quer variantes de enfeite (chifre, capa) nos heróis.
