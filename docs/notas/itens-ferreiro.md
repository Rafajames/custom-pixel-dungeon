# Itens, ferreiro e armas

## Pronto (main)
- **Forja única (16/12, PR 5):** grau Comum/Raro/Épico/Lendário para armas, armaduras, varinhas e exclusivas
  (`Rarity.java` tabelas e poderes, `Forja.java` regras e "de onde vem o dano", `WndForja.java`). Abre no Ferreiro da
  aldeia e na Bancada. Armas/armaduras +15/30/50% (15/30/60 frag., andar 5/25/50); mágicas +35/75/150% (40/80/150,
  andar 30/60/100). Evolução com peças iguais e `Forge.java` foram removidos. Cajado volta com 30% do nível.
- **Runa de Afiar:** só dos chefes de região (`Bosses.reward`) e rara no mercador (1 em 5, 400 ouro). Desde 24/12 também afia arco, besta e o Cajado do Mago (pancada e magia da varinha guardada, `DamageWand.low`).
- **Preço no mercador** (`Merchant.base`, vezes a região): 10 fragmentos 175, Pergaminho de Melhoria 300 (era 600 até 25/12, e 10
  fragmentos valem um pergaminho), Runa de Afiar 400, Elixir de Poder 450.
- **Ankh (26/12, em branch, esperando o ok do James):** 18 garantidos: 5 lojas fixas (aldeia e andares 28, 53, 79 e 106; 250 a 1250 de
  ouro) e 1 em cada visita do mercador viajante (13, andares terminados em 5 menos o 105; 500 vezes a região, até 2500). Antes o do
  mercador era sorte (metade a dois terços das visitas) e custava 750 vezes a região. Nos povoados continua na sorte, a 750. Conta com o
  ouro do robô (rodada de 25/12, sem comprar mais nada além de comida e cura): dava para comprar 9, agora 14. James quer o jogo difícil:
  o limite é o ouro, não dar Ankh de graça. Ankh de reserva vale com a mochila caída (`WndResurrect.keepSpares`).
- **Bracelete do Mestre Ladrão:** botão Roubar no `WndShop` (lojas e mercador; falha = vendedor foge).
- **Armas elementais** (Katana de Gelo, Lâmina Trovejante, Martelo Sísmico, Foice Vampírica): ficam,
  exclusivas; desenhos recoloridos do Shattered.
- Bugigangas do Shattered 4.0 portadas. Encantamentos do SPD 4.0 ajustados.
- Item novo: `tools/novo-item.py arma|cajado|uso`; receita em `docs/RECEITAS.md`.

- **Comidas (20/12, publicado):** `james/Comidas.java` + `james/Festas.java` (datas do Shattered). Bolos e torta de
  abóbora sempre à venda (loja/mercador), sem texto de festa. Comidas de festa só nas datas, sem substituir nada
  (Pasty fixo). Ração de suprimento cai e é vendida. Frutas (`tools/make_frutas.py`) caem do mato alto (1 em 50) e
  são vendidas na loja da vila com tortas de fruta. A isca de carne não é comida (é da Fera Ratazana).

## Preferências do James
- Item tem que fazer sentido (ex.: a aljava que atacava não fazia).
- Não cortar Pergaminhos de Melhoria.
- Comidas: de festa só nas datas, sem substituir as do jogo e sem texto de festa nos bolos/torta; frutas na vila,
  não no mercador.

## Falta (ROADMAP)
- Armas de arremesso em conjuntos (SPD 3.2), depois cristal no estilo 4.0.
- Mais testes da Forja (custos por grupo).
