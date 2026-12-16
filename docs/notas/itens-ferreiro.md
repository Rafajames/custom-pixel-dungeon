# Itens, ferreiro e armas

## Pronto (main)
- **Evolução e raridade** dos itens (`Evolution.java`, `Rarity.java`): fragmentos ao desmontar itens.
  Detalhe em `docs/EVOLUCAO_COMPLETA.md`.
- **Forja do Ferreiro** (`Forge.java`): sobe a arma exclusiva do herói de comum a raro, épico e
  lendário, com fragmentos e andar mínimo. Cajados voltam com 30% do nível.
- **Armas elementais** (Katana de Gelo, Lâmina Trovejante, Martelo Sísmico, Foice Vampírica): ficam,
  exclusivas; desenhos recoloridos do Shattered.
- Bugigangas do Shattered 4.0 portadas. Encantamentos do SPD 4.0 ajustados.
- Item novo: `tools/novo-item.py arma|cajado|uso`; receita em `docs/RECEITAS.md`.

## Preferências do James
- Item tem que fazer sentido (ex.: a aljava que atacava não fazia).
- Não cortar Pergaminhos de Melhoria.

## Falta (ROADMAP)
- Testar no celular as correções de evolução/fragmentos.
- Armas de arremesso em conjuntos (SPD 3.2), depois cristal no estilo 4.0.
- Testes de `Evolution` (custos e bônus).
