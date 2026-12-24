# Crítica dos personagens novos (15/12/2026)

Feita a pedido do James. Serve de guia para qualquer conversa nova: **leia antes de mexer
em qualquer personagem novo.**

O que mudou desde então está na nota de cada um, em [../notas/personagens/](../notas/personagens/), que vale mais que esta página:
o Elemental virou a Druida (21/12) e o Necromante virou subclasse do Invocador (23/12).

## O que o James quer (valem para todos)

- **Poder é botão, não talento.** Poder exclusivo não ocupa vaga na árvore de talentos
  (lá ele parecia "ligado o tempo todo", com a barra amarela cheia). Os poderes liberam
  sozinhos pelo nível da faixa e ficam num **menu igual ao Livro Sagrado do Clérigo**
  (WndClericSpells). Toque usa, segure põe na barra. Modelo pronto: Arqueiro
  (`james/ArcaneBow.java`, `james/WndBowPowers.java`).
- **Poder coerente com a arma e o tema.** O dano dos poderes vem da arma do personagem
  (o arco já faz isso). Nada de poder que não combina (ex.: feixe de mago no Lutador).
- **Item tem que fazer sentido** (ex.: a aljava não atacava e não fazia sentido; virou
  depósito de flechas).
- **Arte só no estilo exato do Shattered**, sempre com referência real do Shattered
  antes de desenhar ("nunca crie coisas com pouca referência"). Ícones **sem fundo**,
  só o desenho, e detalhados como os talentos do Shattered. Nada de ícone repetido.
- **Prévia antes do main** (imagens/GIF), aprovada por ele.

## Problemas encontrados (todos os quatro: Lutador, Espectral, Invocador, Necromante)

1. Poder como talento de faixa (`Fists.tiersOf`, `Fists.powerTalents`). Só o Arqueiro saiu.
2. Faixas sem poder: Lutador e Necromante sem faixa 6; Espectral e Invocador sem 5 e 6.
3. Talentos genéricos: classe e subclasse usam a mesma lista de efeitos
   (`ClassTalents.E`: +dano, sangrar, cura ao matar, +energia) com números diferentes.
4. Ícones repetidos: as 2 subclasses de cada um dividem 1 ícone (`HeroSubClass`), as 3
   habilidades de armadura dividem 1 (`Powers.java`), talentos SC_/AB_ reusam 3 ícones.
5. Bonecos 16 px de largura (Shattered usa 12).

Ícones dos poderes já estão sem fundo (bom).

## Por personagem

**Lutador** (James quer começar por ele)
- Poderes usam `Fists.punch()` (nível + força) e ignoram as Luvas; as luvas dizem
  "+3 por nível", mas só valem no golpe comum (`Hero.java`).
- Luvas desenhadas como dois quadrados vermelhos. Referência: Manopla/Luvas do Shattered.
- "Onda Ancestral" (feixe) parece poder de mago; trocar por algo de luta
  (agarrão, contra-ataque).

**Espadachim Espectral**
- **A Katana de Gelo fica como está (decisão do James, 15/12).**
- Passo Sombra e Toque do Além usam o soco do Lutador, não a katana.
- Texto da escolha cita "Golpe de Gelo", que ele não tem.
- Chapéu de palha largo encosta na borda e lembra samurai. Ref.: Wraith do Shattered.

**Invocador**
- Aliados demais sem ligação: Cópia do Pacto (poderes), Companheiro do Sino (usa o
  desenho do Gnoll) e Legião (armadura).
- Onda de Impacto é um soco. Melhor: poderes de comandar aliados.
- Ícones de Invocar Aliado/Exército são fantasmas, mas aparece uma cópia do herói.
- Arma é o cajado do Mago.

**Necromante**
- Esqueleto de 3 jeitos: Erguer Mortos (poder) = Lanterna das Almas; e Exército Morto.
- Ceifa usa o soco e repete a Ceifa de Almas da armadura.
- Foice do Ceifador usa o desenho da Foice Vampírica.
- Boneco quase todo verde-escuro, some no chão. Ref.: Necromante inimigo do Shattered.

**Elemental**: sem crítica (James talvez troque o personagem).

## Ordem combinada (15/12)

1. Padronizar os quatro: menu de botão, poder liberado por nível, fora da árvore.
2. Depois focar no **Lutador**: dano pelas luvas, poder da faixa 6, troca da Onda
   Ancestral, arte das luvas e ícones de subclasses/habilidades.
3. Depois os outros, um por vez.

## Feito (15/12, branch claude/project-thread-01kdbc, aguardando aprovação)

- Os quatro (Lutador, Espectral, Invocador, Necromante) liberam os poderes pelo nível
  (`Fists.byLevel`), fora da árvore. Menu `WndPowers` abre tocando no tesouro de cada um
  (Faixa, Máscara, Sino, Lanterna), com a ação do tesouro no botão de cima.
- Lutador: poderes somam as luvas (`Fists.gloves`, +3 por nível); Onda Ancestral saiu;
  novos Contra-Ataque (45, faixa 4) e Arremesso (46, faixa 5); Aura Suprema na faixa 6.
  Luvas redesenhadas a partir das Luvas do Shattered (`tools/make_lutador.py`).
- Prévia: `teste.yml` com vitrine=lutador (`FistShow.java`).
- (publicado no main 15/12)
- Lutador, parte 2: talentos próprios em `james/FighterTalents.java` (Faixa Apertada, Guarda Firme,
  Sequência, Jab duplo, Gancho, Nocaute, Desvio, Quebra-guarda). Ícones próprios das subclasses e
  habilidades no padrão do Shattered: o talento da subclasse/habilidade é o ícone dela com uma
  marca no canto (`tools/make_lutador_icons.py`).
- **Pedido do James (15/12):** segurar um poder no menu deixa ele pré-selecionado no **botão de
  ação do canto direito**, como o Livro Sagrado do Clérigo; **não** pôr atalho na barra de baixo
  (`PowerCore.setQuick`). Vale para todos os personagens novos, inclusive o Arqueiro.
- Ainda repetido: os talentos das faixas 5 e 6 (Lendária/Mítica, iguais para todos) usam ícones
  do Lutador.

## Espadachim Espectral: crítica (15/12, segunda rodada)

Pedido do James: fazer sentido com a história de espectro. Gelo deve vir de encostar a lâmina,
e a forma de espectro (Máscara) deve aparecer nos poderes.

**Hoje**
- Poderes: Passo Sombra (faixa 1), Lâmina Esmeralda (2), Toque do Além (3), Duplo Espectral (4).
  Faixas 5 e 6 vazias.
- Os poderes batem com o soco do Lutador, não com a Katana de Gelo. Só o golpe comum congela.
- A Lâmina Esmeralda é verde: não combina com espectro nem com gelo.
- Com a Máscara ligada, nenhum poder funciona (`Fists.choose` checa `Phasing.blocks`). A forma
  de espectro e os poderes nunca se encontram.

**O que combina com a história**
- **Passo Sombra** (ok): aparecer do outro lado do inimigo é de espectro. Trocar o soco pelo dano da katana.
- **Lâmina Esmeralda** → **Lâmina Gélida** (faixa 2): corte azul-branco em linha reta, dano da katana,
  e congela quem é atingido. Mesmo jeito da Flecha de Gelo do Arqueiro.
- **Toque do Além** → **Toque Gélido** (faixa 3): o toque que você citou. Encosta no inimigo,
  congela e, se ele já estiver congelado, o gelo quebra com dano dobrado (como a katana faz hoje).
- **Duplo Espectral** (ok): a cópia combina com espectro. Manter.

**Faixas 5 e 6 (hoje vazias)**
- Faixa 5, **Névoa Gélida**: uma nuvem de gelo em volta de você por alguns turnos. Quem entra
  fica lento e, se você andar dentro dela, congela.
- Faixa 6, **Investida Espectral**: você atravessa parede em linha reta, como espectro, e congela
  quem está no caminho. Dá a ligação direta com a Máscara: o poder só funciona quando você
  está de espectro, e a Máscara libera o uso dele.

**Ícones e textos**
- Os 4 poderes têm ícone próprio, mas a Lâmina Esmeralda é verde e precisa virar azul.
- As duas subclasses (Ceifador e Véu) usam o mesmo ícone do Campeão, e as 3 habilidades
  (Dança das Lâminas, Execução, Véu Espectral) usam o mesmo ícone de Marca da Morte, que também
  é usado pelas habilidades do Necromante.
- A Máscara já está certa: "Você atravessa paredes, cai nos buracos sem se ferir... mas não pode atacar."

**Sugestão de ordem**: (1) poderes usam a katana e a Lâmina vira gélida; (2) Toque Gélido;
(3) faixas 5 e 6; (4) ícones próprios.
Espera ok do James antes de mudar qualquer coisa. Katana fica como está.

## Decisões do James (15/12, noite)

- **Investida Gélida** é o ataque do Espectral, um poder de botão (não armadilha): ele sai da
  casa dele, corre em linha reta até o inimigo, ataca com o dano da katana, congela e deixa o
  rastro de gelo do caminho.
- Subclasse do Espectral: fica o **Véu** (emboscada, sombra, grito). O Ceifador sai. Ideia de
  Algoz do Gelo ainda sem resposta.
- O jogo tem bem mais de 100 andares. Não pensar em "penúltimo andar" como fim: a escala
  dos inimigos (Scaling.java) e o nível do herói precisam funcionar até o fim.
