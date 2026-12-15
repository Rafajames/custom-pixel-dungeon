# Crítica dos personagens novos (15/12/2026)

Feita a pedido do James. Serve de guia para qualquer conversa nova: **leia antes de mexer
em qualquer personagem novo.**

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
