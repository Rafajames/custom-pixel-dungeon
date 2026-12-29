# Molde para criar um personagem novo

Este arquivo é o roteiro que o Claude segue quando o James pede "crie o personagem X".
Os modelos são o **Besteiro** (arma à distância, subclasses, poderes por faixa) e o **Lutador**
(poderes por nível e talentos próprios). A **Druida** foi a última criada assim.
Não começar do zero: copiar a forma destes modelos.

## 1. Antes de programar: perguntas ao James
Só o que não estiver na nota do personagem (`docs/notas/personagens/<nome>.md`):
- Nome e tema (o que é, de onde vem, com que arma ou elemento).
- O que o personagem **não pode** fazer (ex.: o Druida não pisa no Invocador, nada de pólvora).
- Os poderes (3 a 6) e em que faixa cada um aparece.
- As subclasses (2 é o padrão) e o poder próprio de cada uma.
- Uma **referência de arte** real do Shattered Pixel Dungeon para o sprite. Sem referência, não desenhar.

## 2. Onde mexer no código (checklist)
Antes, ler `docs/notas/regras-tecnicas.md`. Cada arquivo novo em `james/` ganha uma linha em `docs/notas/indice-james.md`.
Código próprio fica em `core/src/main/java/com/qsr/customspd/james/`, um arquivo por tema.
Ferramentas de teste e cenas de prévia ficam em `james/testes/`.
- **Classe:** `actors/hero/HeroClass.java` (classe, subclasses, arma inicial, poder de armadura, texto).
- **Tela de escolha:** `scenes/HeroSelectScene.java` já mostra sozinha todas as classes de `HeroClass`. Falta só a
  arte grande: `core/src/main/assets/splashes/james_<nome da classe>.jpg`.
- **Testes:** pôr a classe na lista de `james/testes/Partida.java` (a simulação dos 137 andares).
- **Kit inicial:** `james/StartKit.java`.
- **Poderes:** `james/Fists.java` (índices de poder por classe e por faixa; cada poder com título e cor).
  Poder é botão no menu, **não** é talento de faixa. Poder novo entra no fim da lista, com número que ninguém usa.
- **Tabela de teste dos poderes:** `PowerTableTest.kt` e `james/testes/PowerCheck.java`, no mesmo envio.
- **Talentos próprios:** `james/ClassTalents.java` e um arquivo `james/<Nome>Talents.java` (como o Lutador).
- **Regras especiais:** arquivo próprio em `james/` (como `Besteiro.java`), chamado a partir do `Fists` e do `Hero`.
- **Aba de ficha:** `windows/WndHeroInfo.java` (ícone da arma na aba).
- **Textos:** sempre inglês e português (`docs/notas/idiomas.md`). Nome e descrição em
  `core/src/main/assets/messages/actors/actors.properties` e `actors_pt.properties`; texto no código com `Tr.t`.
- **Itens especiais:** `items/Generator.java` só se o personagem fizer cair algum item.

## 3. Arte (sempre no estilo do Shattered)
- **Sprite do herói:** script próprio em `tools/make_<nome>.py`, que repinta um herói do Shattered pixel a pixel.
  Gera `core/src/main/assets/sprites/chars/james_<nome>.png`. Só o personagem, de lado (sem arma no sprite,
  como o Besteiro).
- **Ícones de poderes:** recortar o fundo (`tools/strip_power_bg.py`). Desenho só, como os talentos do Shattered.
- **Ícones de subclasses e habilidades:** cada um com ícone próprio. Nunca dividir ícone entre duas coisas
  (o Besteiro usa `tools/make_besteiro_icons.py` e `tools/make_bolt_icons.py` como exemplo).
- **Prévia:** mandar a imagem **ampliada** (32x, pixel nítido). A de 16 px borra no celular.
  Pasta: `/mnt/project-files/<nome>/`. A prévia no jogo sai pelo `teste.yml` com `vitrine=<nome>`,
  com uma cena própria em `james/testes/<Nome>Show.java` (como `BowShow.java` do Besteiro).

## 4. Regras que o James já fixou (valem para todo personagem)
- **Poder** tem botão no menu. Segurar o poder no menu só pré-seleciona o botão de ação do canto direito
  (como o Livro Sagrado do Clérigo). **Nunca** colocar atalho na barra de baixo.
- **Poder gasta recurso**: energia ou flecha (o Besteiro gasta virote). Poder aparece na cor do elemento dele.
- **Subclasse** tem poder próprio e ícone próprio.
- **Medieval:** nada de pólvora ou arma de fogo.
- **Sem saves antigos:** não escrever compatibilidade de save.
- **Clérigo não é do James:** não mexer.
- **Crítica antes de mexer:** ler `docs/personagens/CRITICA.md`. Critérios: poder por botão (não por faixa),
  poder que usa a arma equipada quando faz sentido, faixas 5 e 6 preenchidas, ícones sem repetição.

## 5. Ordem de trabalho
1. Nota do personagem em `docs/notas/personagens/<nome>.md` (pronto / preferências / falta) e linha no
   `docs/notas/README.md`.
2. Branch `claude/...` a partir do `main`.
3. Código e arte seguindo o checklist acima.
4. Prévia (imagem ou GIF) enviada ao James. **Nada vai ao `main` sem o ok dele.**
5. Anotar em `docs/CHANGELOG.md`, atualizar a nota do personagem.
6. `bash scripts/check.sh` antes de encerrar.
7. Publicar (`tools/ciclo.sh rapido publicar`) só com o ok do James na conversa.

## 6. Modelo: Besteiro (`ARCHER`)
- Arma: besta de anão (`SpiritBow.besteiro()`), evolui por faixa (`ArcaneBow.java`), menu de poderes na
  Aljava de Virotes (`WndBowPowers.java`).
- Subclasses (`james/Besteiro.java`): Sentinela (visão e tiro de longe) e Artífice (engenhocas, Torre de Besta).
- Poderes: Tiro Perfurante, Virote de Gelo, Chuva de Virotes, Virote do Dragão, Marca do Caçador, Salto Arcano;
  Vigília (Sentinela) e Torre de Besta (Artífice).
- Sprite: `tools/make_besteiro.py` (repintura do Ladino de couro, cabelo preto, calça verde, bota marrom).
- Prévia: `vitrine=arco` (`BowShow.java`).
- Nota: `docs/notas/personagens/arqueiro.md`.

- **Testar na sala de simulação** (`docs/notas/sala-simulacao.md`): o personagem novo entra sozinho na lista de heróis. Não montar outra sala.

## 7. Modelo: Lutador (`FIGHTER`)
- Poderes por nível no menu da Faixa do Campeão, dano soma as Luvas de Combate.
- Talentos próprios em `FighterTalents.java`; ícones próprios de subclasse e habilidade.
- Prévia: `vitrine=lutador` (`FistShow.java`).
- Nota: `docs/notas/personagens/lutador.md`.

## 8. Exemplo mais recente: Druida (`DRUID`)
- Já é personagem do jogo, na vaga do Elemental. Kit e mato alto em `james/Druid.java`, estilingue em
  `james/Slingshot.java`, forma elemental em `james/ElementalForm.java`.
- Subclasses: Elemental (come sementes e vira o elemento, `ElementalForm.java`) e Metamorfa (lobo, urso e pássaro,
  `MetaForm.java`). Talentos em `DruidTalents.java`; missão própria em `Grove.java`.
- Sem aliados (não pisar no Invocador).
- Prévia: `vitrine=druida` (`DruidShow.java`).
- Nota: `docs/notas/personagens/druida.md`.
