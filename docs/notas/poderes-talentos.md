# Poderes, talentos e menu de botão (personagens novos)

## Pronto (no main)
- **Poder é botão, não talento.** Os poderes liberam sozinhos por nível de faixa
  (níveis 2, 7, 13, 21, 31 e 41), sem gastar ponto, e não ocupam vaga na árvore (`Fists.byLevel`).
- **Menu igual ao Livro Sagrado do Clérigo**: tocar no tesouro do personagem abre o menu
  (Faixa do Campeão, Máscara Espectral, Sino dos Pactos; no Besteiro, a aljava).
  Em cima fica a ação do próprio tesouro. Código: `WndPowers`, `WndBowPowers`. A Druida não tem menu: cada poder é um
  botão na barra.
- **Botão de ação**: segurar um poder no menu deixa ele no **botão do canto direito** (como o
  Livro Sagrado). **Nunca** pôr atalho na barra de baixo (`PowerCore.setQuick`). Vale para todos.
- **No máximo 4 talentos nas faixas 1, 2, 5 e 6** dos personagens novos: o quinto some calado (`Talent.limitTier`). O que sobra vai
  para a faixa 3 ou 4 em `initClassTalents`. `TalentTierTest` acusa talento que não aparece.
- **O texto do poder mostra o dano que o inimigo leva** (`Fists.span` e `shotSpan`), com subclasse, talentos e distância.
  Mudou a conta do dano? Mude o texto junto: o `PowerCheck` compara os dois.
- Energia dos poderes fica no buff `PowerCore`.
- Sem livro de habilidades nos personagens novos. A runa vem da missão do Runista (Mestre Teobaldo,
  irmão do Fabricante de Varinhas), não do kit inicial.
- Faixas 5 (Lendária, nível 30) e 6 (Mítica, nível 40). Talentos próprios por personagem
  (ex.: `FighterTalents.java`).

## Talentos de um personagem só, faixas 5 e 6 (27/12, aprovados pelo James)
- Entram no lugar da Sorte Lendária e do Passo do Vento. Código: `ExclusiveTalents`; vitrines `exclusivo_SPECTRAL` e `exclusivo_WARRIOR`.
- **Espectral:** Gelo Eterno (katana e Investida Gélida; não vale para a varinha, a poção nem a bomba; visual de bloco de gelo escolhido pelo James em 27/12) e Estilhaço (golpes e poderes).
- **Guerreiro:** Muralha (só o escudo do selo) e Último de Pé (não salva da fome; vem antes da Fúria Imortal; voltar ao andar não o devolve).
- O Pergaminho de Metamorfose não troca nem oferece estes quatro.
- Se o piloto agradar, os outros oito têm ideias na crítica de 25/12. O Clérigo fica como está.

## Coroa e talentos repetidos (27/12, em branch, espera o ok do James para publicar)
- O James escolheu cinco dos nove pontos da padronização ("Só os que sugeriu"): 1, 2, 3, 4 e 9. Os pontos 5 a 8 ficam para depois.
- **Coroa:** as habilidades batem com a arma equipada (`ClassEdge.crownBlow`), com um fator por personagem (`crown`) para a média ficar como era.
- **Segundo talento da coroa** com efeito, não só dano (`Powers.after`): Soco Meteoro joga longe, Dança das Lâminas deixa lento, Execução assusta,
  Tempestade de Virotes prende, Virote de Cerco empurra, Colheita de Almas sangra.
- **Trocados** (`ClassTalents`): gosto da vitória (pressa por morte), pontas farpadas (lento), matilha (seu golpe com aliado ao lado do inimigo),
  Estandarte (cópias recebem menos dano), Ordem de ataque (as **cópias** batem mais), Magia morta (esqueletos e Cavaleiro batem mais), Ossada (ossos
  prendem), Fio da morte (inimigo com menos da metade da vida), Último suspiro (energia por morte), Névoa (invisível ao apanhar), Passo do véu
  (surpresa), Corpo ausente (desvia mais). Os nomes no código não mudaram.
- O companheiro do Sino não recebe os bônus de aliado. Vitrines `coroa_*` (`CrownShow`).

## Prender quem chega perto (24/12, aprovado pelo James)
- Só para quem luta de longe; no mínimo 3 turnos, também nos chefes. Não vem do arco, do cajado, da besta nem do estilingue.
- Caçadora: veneno na arma de perto, chance por golpe. Druida: vinhas, chance por golpe, só na forma normal. Mago: o escudo
  dos talentos passa para quem bate de perto (5 turnos se inteiro). Besteiro: botão, pulo de uma casa e armadilha de urso.
- Números escolhidos pelo Claude (o James viu e gostou): 25% de chance, 15 turnos de espera do botão, 5 turnos sem poder ser preso de novo, e a
  armadilha prende só o pé (o inimigo colado ainda bate).
- O botão de ação é um só: a armadilha toma o lugar enquanto há inimigo colado e depois devolve o que estava nele.
- Armadilha: ele pediu menor, dentro da casa, com o inimigo pisando nela aberta antes de fechar. Vinhas baixas.
- Código: `Snare`, `BearTrap`, `SnareFx`; desenhos em `tools/make_prender.py`; vitrine `prender`.

## Preferências do James
- Poder tem que **combinar com a arma e o tema**; o dano vem da arma do personagem (arco, luvas,
  katana...), não do soco genérico (`Fists.punch`).
- Talentos não podem ser genéricos (só +dano, sangrar etc. com números diferentes).

## Falta
- Espectral e Invocador (com a subclasse Necromante): poderes ainda usam o soco; faltam poderes nas faixas vazias;
  talentos ainda genéricos (`ClassTalents.E`). Ver cada personagem em [personagens/](personagens/).
- Com a Máscara do Espectral ligada nenhum poder funciona (`Fists.choose`).

## Código (reorganização, sem mudar o jogo)
- `Fists.java` ficou com o soco, os ganchos de dano (`boost`, `counter`, `knock`), o despacho e os saves.
- Efeitos por personagem: `ArcherShots` (Arqueiro), `FighterPowers` (Lutador), `SpectralPowers`,
  `ElementalPowers`, `SummonerPowers`. Nomes das classes de buff continuam dentro de `Fists` (vão no save).

## Especiais do botão de ação (24/12, com o ok do James)
- Todo personagem tem um. Os sete que faltavam ficam em `james/ClassSpecial.java`: Combo Triplo (Lutador), Virote Triplo
  (Besteiro), Investida Gélida (Espectral), Elo de Almas (Invocador), Soco Potente (Guerreiro), Leque de Adagas (Ladino) e
  Enxame (Druida). Carregam jogando (5 acertos; Ladino, 3 ataques surpresa), gastam 1 turno e nenhuma energia.
- Invocador, Guerreiro e Ladino só até escolher a subclasse, que já traz o botão dela.
- O Guerreiro joga o inimigo 2 casas para trás (chefe, 1). James recusou a ideia de bater com o selo ("não faz sentido").
- O botão é um só: o especial pronto toma o lugar do poder ou da munição que estava nele e devolve depois do uso.
- Ícones: `tools/make_especiais_icons.py`. Prévia e conferência: vitrines `especial_CLASSE` (`testes/SpecialShow.java`).
