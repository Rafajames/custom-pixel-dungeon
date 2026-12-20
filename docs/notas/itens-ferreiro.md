# Itens, ferreiro e armas

## Pronto (main)
- **Forja única (16/12, PR 5):** grau Comum/Raro/Épico/Lendário para armas, armaduras, varinhas e exclusivas
  (`Rarity.java` tabelas e poderes, `Forja.java` regras e "de onde vem o dano", `WndForja.java`). Abre no Ferreiro da
  aldeia e na Bancada. Armas/armaduras +15/30/50% (15/30/60 frag., andar 5/25/50); mágicas +35/75/150% (40/80/150,
  andar 30/60/100). Evolução com peças iguais e `Forge.java` foram removidos. Cajado volta com 30% do nível.
- **Runa de Afiar:** só dos chefes de região (`Bosses.reward`) e rara no mercador (1 em 5, 400 ouro).
- **Bracelete do Mestre Ladrão:** botão Roubar no `WndShop` (lojas e mercador; falha = vendedor foge).
- **Armas elementais** (Katana de Gelo, Lâmina Trovejante, Martelo Sísmico, Foice Vampírica): ficam,
  exclusivas; desenhos recoloridos do Shattered.
- Bugigangas do Shattered 4.0 portadas. Encantamentos do SPD 4.0 ajustados.
- Item novo: `tools/novo-item.py arma|cajado|uso`; receita em `docs/RECEITAS.md`.

- **Comidas do Shattered (20/12, branch):** `james/Comidas.java`, desenhos recortados do Shattered por
  `tools/make_comidas.py`. Comemorativas só na loja/mercador (James: "comemorativas para comprar"); ração de
  suprimento cai e é vendida. A isca de carne não é comida (é da Fera Ratazana).

## Preferências do James
- Item tem que fazer sentido (ex.: a aljava que atacava não fazia).
- Não cortar Pergaminhos de Melhoria.
- Comidas: comemorativas só para comprar; as comuns caem no chão e também se compram.

## Falta (ROADMAP)
- Testar no celular as correções de evolução/fragmentos.
- Armas de arremesso em conjuntos (SPD 3.2), depois cristal no estilo 4.0.
- Mais testes da Forja (custos por grupo).
