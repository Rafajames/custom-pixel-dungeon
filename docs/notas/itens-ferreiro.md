# Itens, ferreiro e armas

## Pronto (main)
- **Forja única (16/12, PR 5):** grau Comum/Raro/Épico/Lendário para armas, armaduras, varinhas e exclusivas
  (`Rarity.java` tabelas e poderes, `Forja.java` regras e "de onde vem o dano", `WndForja.java`). Abre no Ferreiro da
  aldeia e na Bancada. Armas/armaduras +15/30/50% (15/30/60 frag., andar 5/25/50); mágicas +35/75/150% (40/80/150,
  andar 30/60/100). Evolução com peças iguais e `Forge.java` foram removidos. Cajado volta com 30% do nível.
- **Juntar itens repetidos (30 e 31/12, pedido do James; versão 1.15, sem prévia a pedido dele):** duas armas, anéis, varinhas ou cajados iguais viram um só, com o maior nível +1, o maior grau e o encantamento da primeira
  arma (ou o da outra). `Merge.java` e `WndMerge.java`; opção "Juntar itens" no Ferreiro e atalho na janela da Forja. **Custa ouro** (James: "não
  seja tudo de graça"): 25 por nível do resultado mais 25 na arma, o dobro em anel, varinha e cajado (`Merge.price`). Os níveis e o grau da peça
  gasta valem o que renderiam na Bancada: cada 10 fragmentos dão mais +1 e o resto volta (+5 com +5 = +8 e 5 fragmentos). Pede os dois identificados e sem maldição. O Cajado do Mago fica de fora, porque é único. Os preços são
  escolha do Claude.
- **Todos os ferreiros com a mesma função (02/01, pedido do James; na versão 1.20):** o da vila inicial, Goban (Carn Dubh), Eithne
  (Caer Rhew) e o das cavernas abrem o mesmo menu (`Smithy.java`): missões próprias, Forja e Juntar itens. Na Forja a mochila abre primeiro; tocar no item mostra forjar, melhorar +1, desmontar e juntar
  (James recusou a opção separada de trocar por fragmentos no menu). Antes a
  troca só existia na Bancada, ao lado do caldeirão da masmorra. Mesmos valores da Bancada, que continua. Camulodun e Emain Ard não têm
  ferreiro (o Capitão Cathal não é um). Teste: `vitrine=ferreiros`.
- **Detalhes do dano só com estudo (27/12, pedido do James; versão 1.2):** `Item.studied`, ligado só pelo Pergaminho de Identificação e
  pelo avaliador. Sem ele a ficha é a do jogo original (sem "de onde vem o dano", sem a frase do grau e sem "Desmontar rende") e a Forja
  esconde a conta. Identificar pelo uso, talento ou poço não liga. O grau continua no nome e no brilho. Vitrine `avaliador`.
- **Fragmentos por tipo (26/12, no `main` desde a versão única de 27/12):** arma, armadura, varinha e anel
  têm fragmentos próprios que só servem no mesmo tipo. 10 fragmentos dão +1 num item do tipo (MELHORAR ITEM). A troca
  antiga por Pergaminho de Melhoria saiu. **O grau rende a mais (29/12, pedido do James; publicado na 1.12):** Raro +5, Épico +10,
  Lendário +20 (`SalvageBench.GRADE`), vale para arma, armadura e varinha, achadas, ganhas ou forjadas; as forjadas ainda devolvem metade do
  gasto. Subir na Forja e desmontar nunca dá lucro. Armadura lendária agora desmonta. Anel não tem grau. Grau emprestado pelo cajado
  à varinha não rende (`Item.lentGrade`). Vitrines `bancada` (contas) e `forja` (telas). Tabela em `FragmentTable`, só nos Registros do diário (James, 02/01: saiu da Bancada, da Forja, do fragmento e da aba própria; em branch). Prévia: `fragmentos/previa_tabela_fragmentos_legivel.png`.
- **Runa de Afiar:** só dos chefes de região (`Bosses.reward`) e rara no mercador (1 em 5, 400 ouro). Desde 24/12 também afia arco, besta e o Cajado do Mago (pancada e magia da varinha guardada, `DamageWand.low`).
- **Preço no mercador** (`Merchant.base`, vezes a região): 10 fragmentos 175, Pergaminho de Melhoria 300 (era 600 até 25/12, e 10
  fragmentos valem um pergaminho), Runa de Afiar 400, Elixir de Poder 450.
- **Ankh (26/12, no `main` desde a versão única de 27/12):** James pediu no máximo 10 à venda e 1 ou 2 da Sacerdotisa. Lojas fixas (aldeia, 28, 53,
  79 e 106; 250 a 1250 de ouro) e mercador viajante só no 15, 45, 65, 95 e 125 (`Merchant.ANKHS`; 500 a 2500). Povoados não vendem.
  De missão: as velas (`Candles`) e o fim do amuleto falso, esse abençoado. Ankh de reserva vale com a mochila caída (`WndResurrect.keepSpares`).
- **Ouro (26/12, em branch):** `Gold.PLENTY` multiplica os montes: 3 até o andar 10, 2 do 27 ao 52, 1,25 do 60 ao 105, 2 do 106 em diante.
  Robô, mesmos mapas: até o andar 10, de 871 para 2899; do 1 ao 27, de 4812 para 9868; do 28 ao 52, de 5222 para 9358; do 53 ao 78, de 13449 para 16590;
  do 79 ao 105, de 22572 para 26608; do 106 ao fim, de 11434 para 20331. Do 1 ao 27, 6 partidas de cada lado; nos outros trechos, 4. Dobrar do 53 ao 105 foi
  testado e recusado: ali já sobrava ouro.
- **Bracelete do Mestre Ladrão:** botão Roubar no `WndShop` (lojas e mercador; falha = vendedor foge).
- **Armas elementais** (Katana de Gelo, Lâmina Trovejante, Martelo Sísmico, Foice Vampírica): ficam,
  exclusivas; desenhos recoloridos do Shattered.
- Bugigangas do Shattered 4.0 portadas. Encantamentos do SPD 4.0 ajustados.
- **Habilidade da Duelista nas 9 armas novas (27/12, versão 1.2):** `Weapons.Skill`, cada uma com a da arma original mais parecida.
  Cortar: trovejante e Aldric; estocada: katana de gelo; golpe pesado: martelo sísmico e porrete; ceifar: as duas foices; furtivo
  (8 turnos): adaga de caça; combinação: luvas. A força segue o tier de agora, com os números das armas originais. Só a Duelista usa:
  o Espectral continua com a habilidade apenas nas armas comuns, porque começa com a katana de gelo e já é forte. Vitrine `duelista`.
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
- **Avaliador (26/12, no `main` desde a versão única de 27/12):** `Appraiser`, na vila, ao lado da loja de madeira (`Villager.ensure`). 1ª avaliação 50 de ouro (tipo e nível), 2ª 150 (grau). Alarme falso em 1 de 4 itens comuns, com brinde.
  Tudo o que mostra grau pergunta a `Rarity.known`: ficha, brilho, cargas da varinha, Forja e Bancada.
- **Arma e armadura achadas nascem com grau (26/12, no `main` desde a versão única de 27/12):** `Rarity.born`, chamado no `random()` de `Weapon` e `Armor`. Chance de Raro, Épico, Lendário: andar 1: 4%, 0, 0; andar 10: 5%, 0,6%, 0,1%; andar 50: 9,5%, 3%, 0,5%; do 100 em diante: 15%, 6%, 1% (varinha: 25%, 11%, 4% em todo andar).
  O grau nasce escondido e conta como presente (`giftRarity`): na Bancada rende só o a mais do grau, sem devolver custo de Forja (a varinha segue a mesma regra); subir dali em diante custa o preço normal. O sorteio vem da semente, do andar e do item, com gerador à parte, para não mudar os mapas. Loja, mercador, avaliador e Fantasma dão sempre Comum (`Rarity.plain`). A transmutação mantém o grau da arma.
  Medido (robô do d1f1a88, 33 partidas com e 33 sem, mesmos mapas, 1 ao 55): 1,16 contra 1,15 mortes por andar (erro 0,13). Do 56 em diante não foi medido.

## Anéis próprios (02/01)
- Anel do Destino (classe `RingOfLuck`) e Anel do Conjurador (`RingOfSorcery`): nomes novos porque os antigos pareciam com "fortuna" e "arcano";
  a cor da joia é sorteada e o anel precisa ser identificado, como os outros (turquesa e rosa entraram no sorteio; James não quer arte nova nos anéis); ícone do canto simples, no nível dos outros (`tools/make_aneis.py`). No branch `claude/project-thread-nmoo4l`, esperando o ok da prévia
  (`/mnt/project-files/aneis/previa_aneis_v3.png`).
