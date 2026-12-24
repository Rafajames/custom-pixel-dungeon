# Transferência: Conversa 03, etapa A4 (robô e relatórios)

| Campo | Resposta |
|---|---|
| ETAPA | A4 |
| STATUS | Pronta. Aprovada pelo James para o `main` (por voz, 23/12). Falta a rodada completa, no teste geral |
| PROBLEMA ORIGINAL | O robô mexia na mochila com o turno andando, e uma partida estragada saía no relatório como normal |
| SOLUÇÃO IMPLEMENTADA | O robô só lê e mexe na partida com os turnos parados e na vez do herói. Cada partida termina com um motivo; só "concluída" fica verde |
| ARQUIVOS ALTERADOS | `james/testes/Explorador.java`, `actors/Actor.java` (1 consulta nova, `isActing`), `desktop/build.gradle` (só no teste automático), `.github/workflows/jogador.yml`, `tools/jogador_resumo.py`, `tools/jogador_situacao.py` (novo), `scripts/check.sh` |
| BRANCH | `claude/project-thread-37tb17`, a partir do `main` `89de01a` |
| COMMIT | "A4: ..." |
| REGRESSÕES IDENTIFICADAS | Nenhuma |
| VALIDAÇÃO EM CELULAR | Não se aplica: nada muda para quem joga |
| DOCUMENTAÇÃO ATUALIZADA | Sim |
| PRÓXIMA ETAPA | Conversa 04, A5 e A6 |

## O robô na vez certa

Contador posto numa cópia: cada decisão, compra e reposição de Ankh é conferida contra a linha dos turnos.

| | Mexidas contadas | Com o turno andando |
|---|---|---|
| Antes (Invocador e Lutador) | 6.000 | 393 |
| Depois (Invocador, Caçadora e Druida, 5 minutos cada) | 13.000 | 0 |

O ritmo ficou parecido: num minuto, com os dois lado a lado, 500 decisões cada.

## Falhas forçadas de propósito

"Antes" é o critério antigo do `jogador.yml` (existe a linha "JOGADOR fim").

| Falha forçada | Antes | Depois |
|---|---|---|
| Turno que nunca termina | **Verde** | Jogo travado, com o lugar do código |
| Tela que para de desenhar | Vermelho, sem motivo | Jogo travado, com o lugar do código |
| Memória cheia na vez da tela | **Verde** | Memória cheia |
| Memória cheia no turno | Vermelho, motivo confuso | Memória cheia |
| Exceção no turno | Vermelho | O jogo fechou sozinho |
| Item vazio na mochila | Vermelho só no limite de tempo | Erro do robô, em segundos |
| Herói sem vida nenhuma | **Verde** | O herói morreu de vez |
| Vez do herói perdida | Vermelho, sem motivo | Jogo travado |

Download recusado, erro de compilação e textura que não abre foram conferidos com registros, não ao vivo.

**Registros reais das noites antigas**, lidos pelo classificador novo: Lutador de 23/12 (925.679 erros) saiu como erro do robô; Invocador de 19/12 também; os do Invocador de 22 e 23/12 como memória cheia; três downloads de 20/12 como download recusado. As partidas boas continuaram "concluída".

## Perguntas que estavam abertas

- **Por que o Invocador do branch `8bbwr3` não chegou ao fim:** memória cheia logo depois de uma entrega da cópia. O registro está em `jogador-resultados`, pasta `conferencia/`. Combina com o defeito da A3 (busca sem fim), já corrigido, mas o registro não mostra o lugar: não dá para provar.
- **Carn Dubh:** reproduzido. O esqueleto do Necromante parava na passagem e o robô ficava esperando, sem perceber. Agora troca de lugar com o aliado, como um jogador, e se ficar 120 decisões parado pula o andar. Antes ficou 60 segundos preso, até o fim do ensaio; depois saiu em 14.
- **Espera maior pelo Maven do `8bbwr3`:** aproveitada em parte (7 tentativas, esperas maiores). Aquele branch não tem mais nada a aproveitar.

## Saiba

- "Herói morreu de vez" fica vermelho: a partida acabou antes do tempo e os números dela estão incompletos. Não é defeito do jogo por si só.
- "PULOU O ANDAR" (antes "TRAVOU") é o robô sem caminho. Acontece em quase toda partida e não deixa vermelho.
- O limite por partida caiu de 330 para 300 minutos, para caberem as tentativas de download no tempo da máquina.
- Os relatórios antigos do branch `jogador-resultados` não foram refeitos.

## O que não foi feito

1. Rodada completa com os 11 personagens: fica no teste geral.
2. Os downloads recusados do `teste.yml` e do `apk.yml`: são da B1.

## Material

`/mnt/project-files/implementacao-auditoria2/ensaios-a4/`. Numa cópia: aplicar `build-espelho.patch`, `python3 det.py COPIA`, `monta.sh COPIA`, `robo3.sh COPIA CLASSE MINUTOS ROTULO`. `JAMES_ENSAIO` escolhe a falha: `turno_preso`, `tela_presa`, `memoria_turno`, `memoria_tela`, `queda`, `mochila`, `morto`, `vez_perdida`.
