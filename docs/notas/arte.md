# Arte

## Preferências do James
- **Só no estilo exato do Shattered Pixel Dungeon.** Antes de desenhar, pegar uma **referência real**
  do Shattered (sprite parecido) e partir dela: recolorir/adaptar é melhor que inventar.
  "Nunca crie coisas com pouca referência."
- "Use elementos do próprio jogo": nada de desenho inventado quando já existe peça parecida
  (gelo da varinha, círculo da prisão, poça etc.).
- **Ícones sem fundo**, só o desenho, detalhados como os talentos do Shattered. **Nada de ícone repetido.**
- Subclasses, coroa, faixas 5 e 6 e Elemental têm ícone próprio, aprovados pelo James em 25/12 (`tools/make_icones_padrao.py`).
- Ícone de talento de subclasse/habilidade = ícone dela com uma marca no canto (padrão Shattered).
- Bonecos: Shattered usa 12 px de largura; os nossos têm 16 e ficam assim (James, 27/12).
- Efeitos: ele não gosta de brilho demais, raios, órbitas e partículas em excesso. Prefere poucas
  coisas bem feitas. Cores por elemento (ex.: gelo azul, fogo laranja, chuva dourada).
- Às vezes ele traz arte do **Gemini**; aí a gente reduz para o tamanho de pixel, tira o fundo e
  testa no jogo (prompts guardados em `/mnt/project-files/.../prompt_*.md`).

## Como fazemos
- Geradores em `tools/make_*.py` (recolorem/montam a partir das folhas do Shattered).
- Folhas de grama/cenário: nunca usar os espaços 167/168/171/172 (são a camada de cima da grama alta).
- Armaduras da coroa (`sprites/items/james_armor_*.png`) e medalhas de vitória (`interfaces/badges/victory_*.png`) próprias, aprovadas pelo
  James em 27/12 (versão 1.3). Geradores em `/mnt/project-files/armaduras-medalhas/`; ver no jogo com a vitrine `medalhas`.

## Falta
- Nada: os bonecos com 16 px ficam como estão (James, 27/12).
- **Heróis redesenhados, PUBLICADOS em 23/12 com ok do James.** O James escolheu o Mago no tamanho normal (16x15) e
  pediu para recriar os outros do mesmo jeito: roupa da arte grande, 32 quadros por armadura. Clérigo fora.
  Sem arma na mão (James, 23/12); a versão com armas está em `herois/com_armas/`. Código em `james/HeroArt.java` (`ON = false` volta aos antigos); ver no jogo com a
  vitrine `herois`. Folhas `sprites/chars/james_hero_*.png`; geradores em `/mnt/project-files/herois/` e `/mnt/project-files/mago/`.
