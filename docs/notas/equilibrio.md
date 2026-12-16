# Equilíbrio, dano e modos

## Pronto (main)
- Jogo linear: herói e inimigos crescem juntos (`Scaling.java`). Por andar além da profundidade:
  vida +3,5%, dano +2%, acerto/esquiva +1,2%, XP +2%. Dá nível ~30 no andar 70 e ~50 perto do 130.
- Faixas de talento 5 (nível 30) e 6 (nível 40).
- Armadura nunca zera o golpe do inimigo (mínimo 1).
- Itens próprios dentro da curva (`Balance.java`): armas de classe 2–15 (+1/+3), flechas 3–9, Armadura Ancestral 4–17.
- **Modo Difícil** (x1,3 vida/dano, +50% inimigos) e **Pesadelo** (x1,6, x2 inimigos), um ou outro.
- Opções do Modo James vêm **todas desligadas** (só efeitos de impacto e 2ª fileira ligados).
- **Cargas infinitas**: quando ligado, nada que gasta carga gasta (`Cheats.refill`). Item novo com
  carga própria precisa entrar lá. Alquimia ficou de fora de propósito.

## Preferências do James
- Nada de herói que não toma dano e mata com 1 golpe.
- Gosta de **muitos Pergaminhos de Melhoria** (várias builds): **não cortar**.
- XP suficiente para liberar todos os talentos.
- O jogo tem **mais de 100 andares** (137 no caminho): a escala tem que funcionar até o fim.

## Falta
- Revisar equilíbrio dos 10+ personagens com partidas registradas (hoje é por sensação).
