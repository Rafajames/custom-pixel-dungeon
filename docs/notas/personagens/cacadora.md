# Caçadora (Huntress)

## Em prévia (23/12, branch `claude/project-thread-5kgllc`)
- **Tiro Espiritual** = visual novo do especial da Atiradora (Marca do Atirador), seguindo a arte do Gemini que o James
  trouxe: puxa o arco, junta energia, o contorno dela acende, solta a flecha com riscos de velocidade; no alvo, estrela,
  anel de runas e faíscas. Vale para tiro rápido, rajada (carrega uma vez) e tiro preciso. O tiro comum não muda.
- Só visual: dano, acerto e turnos são os de antes (a carga leva 0,6 s na tela).
- O arco só aparece no especial, e é o **arco do jogo** (cores do `spirit_bow.png`); fora dele ela segue sem arma na mão.
- Flecha, impacto, explosão e dissipação são os **desenhos do Gemini** recortados (`tools/make_tiro_espiritual.py` ->
  `sprites/james_tiro_espiritual.png`), sem redesenhar: James não gostou da flecha redesenhada.
- `SpiritCharge.java` (arco e carga), `SniperFx.java` (flecha e estouro, por cima da flecha comum escondida em
  `MissileSprite`). A rajada cria a flecha fora da linha da tela: nada de chamada de textura no construtor (fecha o jogo).
- Prévia: `vitrine=atiradora` (`SniperShow.java`).

## Preferências do James
- Arco da altura dela e flecha pequena (pediu menor duas vezes).

## Falta
- Ok do James para publicar.
