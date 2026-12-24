# Caçadora (Huntress)

## Em prévia (23/12, branch `claude/project-thread-5kgllc`)
- **Tiro Espiritual** = visual novo do especial da Atiradora (Marca do Atirador), seguindo a arte do Gemini que o James
  trouxe: puxa o arco, junta energia, o contorno dela acende, solta a flecha com riscos de velocidade; no alvo, estrela,
  anel de runas e faíscas. Vale para tiro rápido, rajada (carrega uma vez) e tiro preciso. O tiro comum não muda.
- Só visual: dano, acerto e turnos são os de antes (a carga leva 0,6 s na tela).
- O arco só aparece no especial; fora dele ela segue sem arma na mão.
- `SpiritCharge.java` (arco e carga), `SniperArt.java`/`SniperFx.java` (flecha e impacto, por cima da flecha comum
  escondida em `MissileSprite`). Prévia: `vitrine=atiradora` (`SniperShow.java`).

## Preferências do James
- Gostou do Tiro Espiritual (23/12), mas pediu arco e flecha menores duas vezes: arco da altura dela, flecha de ~14 px + riscos. A arte do Gemini é adaptada ao tamanho do jogo, não reduzida direto (vira borrão).

## Falta
- Ok do James para publicar.
