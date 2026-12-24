# Transferência: Conversa 04, etapas A5 e A6 (varinha de gelo e testes que medem)

| Campo | Resposta |
|---|---|
| ETAPA | A5 e A6 |
| STATUS | Prontas. Aprovadas pelo James para o `main` (por voz, 23/12) |
| PROBLEMA ORIGINAL | O teste da varinha de gelo acusava falha sem ter testado nada. O teste rápido não percebia regra quebrada: 9 defeitos de propósito passavam com tudo verde |
| SOLUÇÃO IMPLEMENTADA | O teste da varinha procura um lugar livre no andar inteiro. Cada poder e cada especial de cajado é usado de verdade e medido |
| ARQUIVOS ALTERADOS | A5: `items/wands/WandOfFrost.java` (só `selfTest`), `james/testes/AutoTest.java`. A6: `PowerTableTest.kt`, `james/testes/PowerCheck.java` e `ReopenCheck.java` (novos), `AutoTest.java`, `core/build.gradle`, `tools/idiomas.py` (lista de ferramentas) |
| O QUE MUDA PARA QUEM JOGA | Nada. Nenhum valor de equilíbrio foi mexido |
| BRANCH | `claude/project-thread-dchox9`, a partir do `main` `b2b0a10` |
| COMMITS | "A5: ..." e "A6: ..." |
| REGRESSÕES IDENTIFICADAS | Nenhuma |
| PRÓXIMA ETAPA | Conversa 05, B1 e B2 |

## A5

- Todos os andares: **4.004 testes, 0 alarme falso**, 156 deles com o herói num lugar sem casa livre ao lado.
- Os 6 defeitos de propósito foram acusados em 32 de 32 posições cada; um sétimo (gelo de 60 turnos) também.
- Sem lugar no andar inteiro: "FALHA varinha de gelo: NAO RODOU". Esse aviso foi lido no código, não aconteceu em nenhum andar.
- O teste não tem teto de dano: gás ou armadilha do andar pode somar, e um teto deu 2 alarmes falsos no ensaio.

## A6: o que passou a ser testado

| Parte | Onde roda | O que confere |
|---|---|---|
| Tabela | `core:test` (`PowerTableTest`) | 58 poderes: número, nome, custo, texto nos dois idiomas, dono e nível. Os 17 sem uso não são entregues a ninguém. Custo mínimo 1 |
| Medidas | Teste dos andares (`PowerCheck`) | 41 poderes em uso e 18 cajados com 3 e 4 cargas: energia, dano, cura, duração, alcance, empurrão, aliados |
| Salvar e abrir | Teste dos andares (`ReopenCheck`) | 47 coisas iguais depois de salvar e Continuar: herói, talentos, itens, mochila dentro da mochila, efeitos, energia, botão, cópia e o que ela carrega, esqueleto, inimigo, item no chão |
| Zero testes | Os dois | `core:test` sem nenhum teste fica vermelho. O teste dos andares fica vermelho se faltar andar, varinha, medidas, salvar, volta no tempo ou escadas |

`CopyCheck`, `PathFinderTest`, `SaveCheck` e `HoldTurnsTest` continuam como estavam.

## Defeitos de propósito, numa cópia

| Defeito | Quem acusou |
|---|---|
| Punho de Fogo custa 2 em vez de 20 | Tabela e medida |
| Punho de Fogo com dano 10 vezes maior | Medida |
| Virote do Dragão sem dano | Medida |
| Pacto de Sangue machuca em vez de curar | Medida |
| Lutador recebe um poder sem uso | Tabela |
| Virote de Gelo dura 60 turnos | Medida |
| Especial com 4 cargas 10 vezes mais forte | Medida (13 cajados) |
| Especial do Crescimento não prende | Medida |
| Especial da Transfusão cura sem limite | Medida |
| A mais: gravação esquece a energia, o botão de ação ou a carga da cópia | Salvar e abrir (os 3) |
| Nenhum defeito | Tudo verde |
| Pasta de testes vazia; lista de andares vazia | Vermelho nos dois |

**Alarme falso:** 20 repetições seguidas (77 medidas e um salvar e abrir em cada), 0 alarme falso.

## Achados, não corrigidos

1. **Cavaleiro de Osso e Exército devolvem a vez ao herói antes de cobrar a energia**, durante a animação das almas. No ensaio acelerado o herói ficou livre com a energia ainda cheia. Em velocidade normal não foi medido: pode dar para agir de graça nesse instante. Avaliar junto com a A7.
2. **Dreno e Ceifa do Necromante curam pelo dano antes do aumento de 25% da subclasse.** O teste usa o valor de hoje. Se for para mudar, é decisão do James.
3. **E1:** o texto das formas animais fala em "metade ao trocar de animal", mas virar custa 1. Continuam valendo os outros textos já anotados na auditoria.
4. `Fists.cast` (usado só nas prévias) não sabe usar a Chuva de Meteoros. No jogo, pelo botão, funciona.

## Saiba

- **Quem mudar o equilíbrio de propósito muda o número no teste junto**: `PowerCheck.java` (dano e efeito) ou `PowerTableTest.kt` (custo e dono).
- Os limites de dano são exatos, e a média tem folga para o sorteio não dar alarme falso. Uma mudança pequena no dano pode passar; o dobro não passa.
- `JAMES_PODERES=20` pula os andares e repete só as medidas 20 vezes. Serve para a C2 (comparar antes e depois).
- Chuva de Meteoros é testada pelo botão de ação, como no jogo.

## O que não foi feito

Teste no celular: não se aplica, nada muda no jogo.

## Material

`/mnt/project-files/implementacao-auditoria2/ensaios-a5-a6/`: `gelo.py` planta os defeitos da varinha, `defeitos.py` os dos poderes, sempre numa cópia. `JAMES_MUT` escolhe qual.
