# Porte do Shattered 4.0 — estado

> **Histórico.** Não descreve o jogo de hoje: as etapas 1 e 2 estão no jogo e o branch `apk` foi aposentado.
> Atual: [../ROADMAP.md](../ROADMAP.md) e [../notas/publicacao-ci.md](../notas/publicacao-ci.md). A lista `clerigo_ganchos_spd.txt` ainda serve de consulta.

Branch: `feature/complete-game-evolution`. Publicação: push na branch `apk` (gera o release `latest`).

## Etapa 1 — Bugigangas: CONCLUÍDA e publicada (build 71)
Pendente: Resina Prodigiosa (precisa da expansão das varinhas amaldiçoadas do 2.5).

## Etapa 2 — Clérigo igual ao do Shattered: PUBLICADA (ganchos principais)
Feito e compilando:
- `actors/hero/spells/*` (30 feitiços), `items/artifacts/HolyTome`, `actors/hero/abilities/cleric/*`,
  `windows/WndClericSpells`, `actors/buffs/GreaterHaste`, `ui/ItemButton`.
- 26 talentos (Talent.java, ícones `TALENT_ICON_SPD_*`), subclasses PRIEST/PALADIN, habilidades de armadura,
  Tomo Sagrado no kit inicial, textos pt/en, ícones de feitiço/efeito (`HERO_ICON_SPD_*`, `BUFF_SPD_*`).
- Ponte de compatibilidade: `james/Compat.java`.
Feito: ganchos de combate, armas, armaduras, talentos, varinhas, nível e inimigos. Falta (menor): Imagem Espelhada, Esqueleto, Rei Anão, glifos Antimagia/Pedra, procs de artefatos do Sacerdote.
Lista completa (arquivo:linha no Shattered): `docs/porte/clerigo_ganchos_spd.txt`.
Ordem sugerida: Char, Hero, Armor, Weapon, Talent, Artifact, Mob, Level, Wand, comida, demais.
Só publicar na `apk` quando o teste automático passar com um Clérigo jogando.

## Próximas etapas
3. Armas de arremesso em conjuntos + Guerreiro 3.1
4. Salas, terrenos, inimigos raros, campeões
5. Missões novas (Ferreiro, Gnolls, Imp)
6. Interface, diário, visual 4.0, IA nova, varinhas amaldiçoadas 2.5 (+ Resina Prodigiosa)
