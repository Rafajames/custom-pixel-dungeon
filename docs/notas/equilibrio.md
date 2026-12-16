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

## Pronto (16/12): armas do início e força
- **Armas iniciais crescem com a força** (`Strength.java`, `Weapons.Base`): Katana de Gelo, Adaga,
  Foice, Maça e as elementais batem como a arma de tier mais alto que a força aguenta
  (14 tier 3, 16 tier 4, 18 tier 5). Força 10 continua igual (2–15).
- **Arco Espiritual aceita Pergaminhos de Melhoria**: cada um soma +1 no mínimo e o tier da força no
  máximo (como arremesso). A raridade da forja agora soma no dano do arco (antes não somava).
- **Cajado do Mago e Grande Cajado** (`MagesStaff.strTier`): pancada cresce com a força (Grande Cajado parte do tier 4).
- **Arco como arma principal** a partir do nível 13 (`SpiritBow.MAIN_LEVEL`): equipa na mão; tocar no inimigo atira (`Hero.handle`).
- Teste de dano (`JAMES_VITRINE=dano`): força 10/18/26, compara com armas achadas, pega os 2 andares
  mais fundos do caminho e mede uma vez por andar. Dano negativo do Anão Armado vem do mod More Mobs
  (`min_damage: -10`); no combate vira 0.

## Preferências do James
- Nada de herói que não toma dano e mata com 1 golpe.
- Gosta de **muitos Pergaminhos de Melhoria** (várias builds): **não cortar**.
- XP suficiente para liberar todos os talentos.
- A **força do herói deve influenciar** o dano das armas; arma inicial não pode ficar para trás (16/12).
- O jogo tem **mais de 100 andares** (137 no caminho): a escala tem que funcionar até o fim.

## Partida registrada (16/12)
- `JAMES_VITRINE=partida` (`Partida.java`): os 12 personagens jogam do andar 1 ao 137 com os números
  reais (golpe comum, sem poderes/aliados/varinhas/poções; vida cheia a cada andar; melhorias e força
  dos andares sorteados). Grava `PARTIDA ...` no relatório e `partida.csv` no branch `relatorio`.
- Resultado 1ª vez: nível 13 no andar 27, 32 no 80, 40 no 105, 50 no ~123. Andares 1–79 fáceis
  demais (chefes quase não machucam); 80–104 apertam (Guerreiro, Ladino, Duelista, Elemental morrem);
  105–137 viram muro para todos (2 a 4 vidas por andar). Planilha e gráfico em `/mnt/project-files/partida/`.
- Modo "estratégia" (roda junto): varinha (2 tiros por luta, todas as cargas no chefe), Poção de Cura abaixo de 30%
  (~1 a cada 3 andares) e descanso de 10% entre lutas. Ninguém morre antes do 107, mas o muro do 105+ continua.
  Gastar melhorias na varinha piorou o fim: o dano da varinha não acompanha a vida dos inimigos que cresce por andar.
  Ainda falta simular poderes e aliados.

## Falta
- Decidir com o James como suavizar o salto depois do andar 80 e o muro do 105+ (e o começo fácil).
