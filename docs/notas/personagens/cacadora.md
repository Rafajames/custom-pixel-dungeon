# Caçadora (Huntress)

## Pronto (main, 23/12)
- **Tiro Espiritual**, o especial de toda Caçadora (`SpiritFocus.java`): a cada 5 flechas do arco que acertam um
  inimigo, o botão de ação acende e fica até usar. Nunca erra, triplo do dano da flecha (era o dobro até 24/12) (`SHOTS` e `POWER`).
  Mira sozinho no último alvo ou no inimigo mais perto. A contagem aparece na barra de efeitos e fica no save.
- O botão é um só: a Marca do Atirador (Atiradora) tem a vez enquanto dura; depois o Tiro Espiritual volta.
  O especial da Atiradora não mudou. O Besteiro não tem este tiro.
- Visual: arco do jogo (cores do `spirit_bow.png`), que só aparece nesse tiro; flecha, impacto, explosão e faíscas são os
  **desenhos do Gemini** recortados por `tools/make_tiro_espiritual.py` (também faz os ícones).
- `SpiritCharge.java` (arco e carga), `SniperFx.java` (flecha e estouro, por cima da flecha comum escondida em
  `MissileSprite`). Nada de chamada de textura nos construtores: fora da linha da tela, o jogo fecha.
- Teste e prévia: `vitrine=atiradora` (`SniperShow.java`).

- **Arma da mão x arco** (24/12, no branch, esperando ok): tocar num inimigo fora do alcance da arma da mão atira com o
  arco (antes ela andava até ele). Dentro do alcance, golpeia. `vitrine=alcance`.

## Preferências do James
- Arco da altura dela e flecha pequena (pediu menor duas vezes).
- Arte que ele traz e aprova: recortar, não redesenhar.

## Falta
- Retorno do James depois de jogar (5 flechas e triplo do dano, medido em 24/12 na vitrine `equilibrio`).
