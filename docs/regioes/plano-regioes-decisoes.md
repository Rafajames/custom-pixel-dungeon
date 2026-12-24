# Regiões por tema, mini chefes e menu de mundo (plano fechado em 08/12/2026)

> **Histórico.** Não descreve o jogo de hoje: o plano foi programado (mapa, regiões, mini chefes e povoados), menos as entradas extras da masmorra.
> Atual: [../notas/regioes-andares.md](../notas/regioes-andares.md), [../notas/chefes.md](../notas/chefes.md) e [../notas/povoados.md](../notas/povoados.md).

Status: **planejado, nada programado.** Decidido pelo James em conversa; serve de guia para implementar depois.

## 1. Estrutura
- 136 andares em 5 **regiões**, cada uma fechada por um chefe de região (andares mostrados 27, 52, 78, 105, 136; a aldeia é o andar 1).
- Cada região é dividida em **mini regiões** (5+5+5+5+6 = 26). Cada mini região usa **um tema (bioma)**: mesmo piso e parede por vários andares seguidos, com **pouca variação** (cores irmãs do mesmo desenho). A troca de estilo acontece na virada de mini região.
- **Cada mini região termina num mini chefe** (21) e as 5 regiões terminam no chefe de região (os 5 já existentes). Ficam no último andar da faixa.
- Inimigos continuam presos à região, como hoje (`tools/make_equilibrio.py`).
- Achado: dos 136 cenários só **97 desenhos** diferentes (o resto é o mesmo desenho com a cor trocada, medido por luz e sombra, aproximado). Cada mini região deve usar um desenho diferente dos vizinhos.

## 2. Mini regiões, desenhos e andares
Desenho principal (variação leve = cores irmãs entre parênteses). Andares mostrados.

**Região 1 · Esgotos e natureza (1–27), povoado: vila inicial**
1. Esgotos 2–7: Sewer (poluído, escuro)
2. Colmeia e aranhas 8–12: Honeycomb (Spider Nest)
3. Praia 13–17: Beach (Costa dourada)
4. Floresta 18–22: Forest (Mata fechada, Campina, Selva)
5. Jardins 23–27: Gardens (Jardim aquático, Estufa celeste)

**Região 2 · Prisão e terror (28–52), povoado: vilarejo**
1. Prisão 28–32: Prison (Celas douradas, Musgosa, Peste, Tortura)
2. Cripta 33–37: Old Crypt (Necrópole, Terras mortas)
3. Templo maldito 38–42: Cursed Temple (Covil de carne, Asilo)
4. Assombração 43–47: Ghost (Mansão fantasma, Halloween)
5. Frio e oriente 48–52: Coldhouse (Salão oriental, Cárcere nevado)

**Região 3 · Cavernas e gelo (53–78), povoado: cidade pequena**
1. Cavernas 53–58: Caves (Caverna mágica, Safira, Turquesa)
2. Gelo 59–63: Ice Caves (Geleira, Gelo e neve, Cavernas brancas, geladas)
3. Gnolls e kobolds 64–68: Gnoll Village (Toca kobold, Cavernas festivas)
4. Lava e dragão 69–73: Lava Mines (Forja, Gruta e Covil do dragão)
5. Gemas 74–78: Crystal Caves (Jade, Rubi, Esmeralda, Gruta goblin, Minas gnoll)

**Região 4 · Cidade e torre (79–105), povoado: cidade**
1. Cidade 79–84: City (Cidade de pedra, dourada)
2. Torres 85–90: Mage Tower (Violeta, Portões de ferro, Âmbar, Jade)
3. Templos 91–95: Stone Temple (Templo antigo, Cidade antiga)
4. Castelos 96–100: Citadel (Castelo gótico, Cofre do tesouro)
5. Vilas 101–105: Village (Refúgio, Festival, Cidade rubra, safira)

**Região 5 · Salões, abismo e espaço (106–136), povoado: capital**
1. Salões 106–111: Halls (Fortaleza, Ruínas, Inferno, Salão rubro)
2. Abismo 112–116: Abyss (azul, rubro, verde)
3. Vazio 117–121: Void (Vazio profundo, Oco)
4. Laboratório espacial 122–126: Labs (Alojamento, Manutenção, Engenharia, Segurança)
5. Contenção alienígena 127–131: Containment (Planeta alienígena)
6. Gelo e veneno 132–136: Frost Archive (Salão gelado, tóxico, violeta)

Obs.: as ordens de R1 e R2 foram ajustadas para o caminho seguir o terreno do mapa (a confirmar).

## 3. Progressão e mundo
- **Cada região só abre depois de vencer o chefe da anterior** (não dá para pular com arma forte).
- Ao vencer o chefe de uma região, abre um **portal para o povoado** dela, onde se completam as missões. Do povoado, o jogador escolhe para onde ir entre as regiões já liberadas.
- Cada região tem um **povoado** que cresce com o nível: vila, vilarejo, cidade pequena, cidade, capital; cada um com história de fundo, missões e personagens. **A sacerdotisa fica só na primeira vila.**
- Visão de futuro: a dungeon é **mundial/continental e interligada**, com entradas em vários locais (depois da história). Pensar nisso ao escrever a história.

## 4. Menu de regiões (dois níveis)
- Usar **fonte e janelas do próprio jogo** (`fonts/pixel_font.ttf`, `interfaces/window.png`, botões); celular em **retrato**.
- Nível 1, **mapa-múndi**: 5 povoados ligados por um caminho; regiões fechadas escuras com cadeado; o herói anda pelo caminho até a região escolhida (como o mapa do Mario).
- Nível 2, **mapa da região**: ao chegar, abre o mapa dela com as mini regiões numeradas no caminho; o jogador escolhe a mini região de destino (lista com andares + botão "Ir para..."). Mesma velocidade do herói nos dois níveis; herói pequeno; o sprite é o da **classe escolhida** no início.
- Arte: mapa-múndi vertical gerado no Gemini, **sem texto** (nomes entram com a fonte do jogo); telas das regiões = recortes ampliados do mesmo mapa (ou aproximações geradas por `prompts-gemini.md`). Prévias: `previa-menu.gif`, `previa-regioes.png`. Base: `WndFloors` existente.
- Posições dos nós no mapa são aproximadas; ajustar ao implementar.

## 5. Etapas de implementação (ordem a escolher)
A. Cenários por mini região (tabela nova; teste automático nos 136 andares).
B. Mini chefes (21) no fim de cada mini região, usando os chefes de arena planejados (hoje o mini chefe antigo está desligado e as arenas não foram programadas).
C. Portal do chefe para o povoado + liberar a região seguinte só depois do chefe.
D. Menu de regiões em dois níveis com o mapa animado.
E. Povoados 2 a 5 com NPCs e missões; história de fundo.
F. Entradas extras da dungeon mundial (depois da história).

## 6. Em aberto
- Escolher a etapa para começar (sugestão: A).
- Confirmar as ordens novas de R1 e R2; quais chefes viram mini chefes; nomes e história dos povoados.
- Se as artes das regiões serão recortes ou aproximações geradas.

## Arquivos desta pasta
`mapa-mundo.jpg` (base do mapa), `previa-menu.gif`, `previa-regioes.png`, `prompts-gemini.md`.

Cópia no repositório: docs/regioes/ (branch apk) com mapa-mundo.jpg, previa-menu.gif, previa-regioes.png e prompts-gemini.md.

## Decisões do James (08/12/2026, 23h41)
1. Ordem de R1 e R2 como na proposta (R1: Esgotos, Colmeia e aranhas, Praia, Floresta, Jardins; R2: Prisão, Cripta, Templo maldito, Assombração, Frio e oriente).
2. Mini chefes têm que combinar com o tema da mini região (nada de chefe de fogo em região de gelo). Ao fazer a etapa B, escolher entre os chefes/arenas existentes por tema.
3. Nomes dos povoados inspirados nos celtas e povos da época, ligados ao tema. Sugestões (a confirmar): R1 Aberlas (foz, litoral), R2 Carn Dubh (cairn negro, perto das ruínas e do cemitério), R3 Caer Rhew (forte do gelo), R4 Camulodún (fortaleza murada), R5 Emain Ard (capital alta, no topo).
4. Telas das regiões = recortes ampliados do mapa, como na prévia (previa-menu.gif e previa-regioes.png já estão em docs/regioes/ como referência).
5. Começar pela etapa A.

## Etapa A — FEITA (08/12/2026)
- `tools/make_mini_regioes.py` troca o cenário e os inimigos de 130 andares (ids e ordem mantidos; chefes, aldeia e missões intactos). Principal nos andares pares da mini região, variações leves nos ímpares; inimigos por mini região (andar inicial de cada região mantém os originais).
- R3 Gemas sem Gruta goblin (é base de cidade); usa Minas gnoll.
- Teste rápido no CI passou (25 andares) e o APK foi publicado na apk. Falta o James ver no jogo.

## Etapa D (e trava da etapa C) — FEITA (13/12/2026)
- Menu em dois níveis no Portal Arcano da vila: `james/WndWorld.java` (mapa-múndi) e `james/WndRegion.java` (mapa da região), base `MapWnd`, dados em `Regions.java`.
- Trava: região abre quando o andar mais fundo alcançado passa do chefe da anterior; dentro da região, até a mini região mais funda alcançada.
- Falta da etapa C: portal do chefe para o povoado (feito na etapa E).

## Etapa E (e portal da etapa C) — FEITA (13/12/2026)
- Povoados 2 a 5 em `levels/PovoadoLevel.java` (mapas em texto) e `james/Towns.java` (moradores, missões, mercador, portal do chefe).
- Ao vencer o chefe da região abre um portal para o povoado; o povoado liga o andar do chefe à região seguinte por escadas.
- Falta: etapa B por tema (feita logo depois).

## Etapa B — FEITA (13/12/2026)
- `Bosses.MINI_BOSS`: um mini chefe por mini região, escolhido pelo tema, no último andar livre dela, com o cenário da mini região (`BossFloor.theme`). Prévia: vitrine `chefes` (`ArenaShow`).
- Sem repetição (James, 13/12): Rainha Aranha nova (Colmeia), Mímico nos Castelos, chefes novos Rasgador Ancestral (Abismo), Olho do Vazio (Vazio) e Protótipo DM-X (Lab. espacial), feitos de figuras do jogo recoloridas (`tools/make_aranha.py`, `tools/make_chefes_novos.py`). Lorde Demônio, Senhor das Trevas e Máquina de Guerra viram inimigos errantes nessas 3 mini regiões (`RareMobs.Wanderer`).
