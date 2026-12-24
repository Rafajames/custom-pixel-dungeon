# Transferência: Conversa 02, etapas A2 (entrega da cópia) e A3 (busca de caminho)

| Campo | Resposta |
|---|---|
| ETAPA | A2 e A3 |
| STATUS | Prontas. Aprovadas pelo James para o `main` (por voz, 23/12). Falta o teste geral e o celular |
| PROBLEMA ORIGINAL | A2: o jogo fechava ou perdia item se a tela agisse durante a entrega. A3: a busca de caminho podia nunca terminar e encher a memória |
| SOLUÇÃO IMPLEMENTADA | A2: o herói fica ocupado desde o começo da entrega. A3: sem vizinho mais perto, ou se a próxima casa é bloqueada, a busca responde "sem caminho" |
| ARQUIVOS ALTERADOS | `james/PactCopy.java`, `SPD-classes/.../utils/PathFinder.java`; testes `CopyCheck.java`, `AutoTest.java`, `PathFinderTest.kt` |
| BRANCH | `claude/project-thread-7lb3ux`, a partir de `claude/project-thread-qxl8ox` |
| COMMIT | Um para cada: "A2: ..." e "A3: ...". Inicial: `a6b9477` |
| REGRESSÕES IDENTIFICADAS | Nenhuma |
| VALIDAÇÃO EM CELULAR | **Pendente** |
| DOCUMENTAÇÃO ATUALIZADA | Sim |
| PRÓXIMA ETAPA | Conversa 03, A4 |

## A2: as cinco situações (entrega segurada no meio, de propósito)

| Situação | Sem conserto | Só A2 | Só A3 | As duas |
|---|---|---|---|---|
| A cópia pega item do chão | Fecha | Passa | Fecha | Passa |
| A cópia abre baú e gasta a chave | Fecha | Item chega | Fecha | Item chega |
| O jogador toca num atalho | Fecha | Passa | Fecha | Passa |
| A cópia calcula caminho na vez do inimigo | Memória cheia | Passa | Passa | Passa |
| O robô calcula caminho na vez do inimigo | Memória cheia | Passa | Passa | Passa |

- **Entregas repetidas:** cópia tentando andar a cada quadro, entrega atrasada de propósito, cada item conferido um a um. Sem conserto o jogo fechou nas duas rodadas, a mais longa com 36 entregas. Com A2, 7 rodadas de um minuto, 1.678 entregas: nenhum item sumiu ou dobrou.
- **Tempo:** 8 itens em 5,0 s sem o conserto e 5,2 s com ele, 30 passos nos dois. Uma partida de cada; a diferença cabe na variação.
- **O instante entre `ready()` e `h.busy()`:** ver a seção 12 do registro. Não foi fechado.

## A3: busca de caminho

- 100.000 buscas em 4.000 mapas: caminhos idênticos aos do código antigo (98.511 caminhos, 1.489 sem caminho).
- Outra linha refazendo a tabela sem parar: o código antigo travou nos 2 ensaios, em até 144 buscas. O novo fez mais de 126.000 em cada um, com memória estável em 2 MB.
- **Mudança em relação à auditoria:** a condição tem uma segunda parte, que recusa casa bloqueada. Só a primeira deixava passar 0,5% de caminhos por dentro de parede.
- Quem chama `find` (herói e inimigos) já tratava "sem caminho": espera a vez seguinte.
- **É proteção, não cura.** A tabela continua dividida entre as duas linhas. `Dungeon.passable` também é dividida.

## Testes fixos

- `CopyCheck` (teste rápido) e `PathFinderTest` (4 testes, antes de montar o APK). No código sem os consertos, os dois ficam vermelhos.
- Teste rápido local e GitHub: ver o commit publicado no `main`.

## O que não foi feito (pedido do James: testes rápidos agora, teste geral depois)

1. As 6 partidas longas do Invocador. Foram 3 de 4 minutos, com 44 entregas e nenhuma queda. O defeito é raro: isso não prova que ele sumiu, quem prova são as situações forçadas.
2. Celular do James.
3. **Defeito novo, só anotado:** se as duas linhas montarem a tabela ao mesmo tempo, o jogo pode fechar com `ArrayIndexOutOfBoundsException` em `buildDistanceMap`. Só apareceu no ensaio extremo. Avaliar com a A7.

## Material

`/mnt/project-files/implementacao-auditoria2/ensaios-a2-a3/`. Numa cópia, aplicar `build-espelho.patch` (pasta `auditoria2/dados`) e `ensaio-entregas.patch`. `monta.sh COPIA`, depois `cena.sh COPIA muitas ROTULO`, com `JAMES_A2=1` (conserto), `JAMES_LONGE=1` (herói chega andando), `JAMES_PASSO=0` e `JAMES_LENTO=4` (milésimos por item). `T.java` é o ensaio da busca.
