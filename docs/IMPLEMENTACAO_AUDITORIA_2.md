# Implementação da segunda auditoria: registro oficial

Atualizado na Conversa 08 (24/12/2026, horário de Manaus). Toda conversa lê este arquivo no começo e o atualiza no fim.

**Situação em uma linha:** plano terminado. A1 a A7, B1, C1, D1 e E1 prontas; C2 dispensada; C3 e C4 aprovadas pelo James para depois do teste geral; B2 dispensada por ele em 24/12. No teste geral (seção 13), a parte do GitHub passou; falta a do celular.

## 1. Objetivo geral

Deixar o jogo mais estável, confiável e fácil de evoluir, sem perder o que já funciona. Uma etapa por conversa,
em passos pequenos, com teste antes e depois.

## 2. Referência

- Auditoria: [Segunda auditoria técnica](https://claude.ai/artifact/S9g5eipJdoepPN54NNa1YL) (20 seções). A primeira auditoria errou a causa das quedas: não usar.
- Material dos ensaios: `/mnt/project-files/auditoria2/` (pasta do projeto, fora do repositório). Começar por `LEIA-PRIMEIRO.md`.
- `ensaios/cinco-consertos-A1-A5.patch` é **rascunho**: tem código só de ensaio (`JAMES_MUT`, `JAMES_SEMPOVOADO`, `selfTestHoje`). Não aplicar inteiro.

## 3. Commit inicial

`main` = `06ce190fb80a52f30ae1d4c17fc272eb8406ea55`, o mesmo da auditoria. Durante a Conversa 01 o `main` avançou para `1864155` (Tiro Espiritual), já juntado ao branch da A1.

## 4. Estado do projeto na Conversa 00

| Ponto | Situação conferida |
|---|---|
| `main` | `06ce190`, APK e teste rápido verdes |
| Versão publicada | release `latest`, build 819, `pixel-james.apk` de 31.024.306 bytes |
| Proteção do `main` | Não existia (ver B2) |
| Pedidos de junção (PR) abertos | Nenhum |
| Rascunhos dos consertos | Os 5 patches de ensaio ainda encaixam no `main` (conferido sem aplicar; não foram compilados nesta conversa) |
| Pacote do app instalado | `com.qsr.customspd.indev`. Corrigido no `CLAUDE.md` e nas notas na C1 |

### Trabalho não integrado (não apagar, não juntar sem ok)

| Branch | O que é | Efeito nas etapas |
|---|---|---|
| `claude/project-thread-5kgllc` | Tiro Espiritual da Caçadora, em andamento em outra conversa | Mexe em `AutoTest`, `SpiritBow` e `MissileSprite`. Não toca nos arquivos de A1 a A3. Cuidado na A6 |
| `claude/project-thread-8bbwr3` | Copia as listas da mochila em `Item.java` e muda esperas do `jogador.yml` | Avaliado: a A2 trata a causa e a A4 aproveitou a espera. Nada mais a juntar |
| `claude/project-thread-pypg5u`, `4wsk62`, `odtkc7`, `2hf42q` | Conteúdo já presente no `main` | Nenhum |
| `claude/project-thread-xrah49`, `27y2ht`, `c7qmsd`, `opxyui`, `oxbuuj`, `claude/previa-lama`, `claude/previa-terra-antiga` | Commits antigos (11 a 21/12) que não estão iguais no `main`. Conteúdo não examinado | Nenhum conhecido. Ficam onde estão |

`relatorio`, `previas` e `jogador-resultados` são gerados pela automação.

## 5 e 6. Etapas

| Conversa | Etapa | Depende de | Situação |
|---|---|---|---|
| 00 | Planejamento | | **Concluída** |
| 01 | A1 Salvamento seguro | | **Aprovada para o `main`.** Falta o celular |
| 02 | A2 Entrega da cópia; A3 Busca de caminho | 01 | **Prontas e aprovadas para o `main`.** Falta o teste geral |
| 03 | A4 Robô e relatórios | A1 | **Pronta e aprovada para o `main`.** Falta a rodada completa |
| 04 | A5 Varinha de gelo; A6 Testes que medem | A1, A2 e A3, que viram testes fixos | **Prontas e aprovadas para o `main`** |
| 05 | B1 Publicar só com tudo verde; B2 Proteger o `main` | A5. B2 só depois de B1 validada | **B1 pronta e ensaiada. B2 dispensada pelo James em 24/12** |
| 06 | C1 Documentação e índice | Melhor depois de B1, para descrever a trava real | **Pronta e aprovada para o `main`** |
| 07 | D1 Dois talentos; E1 Textos e opções | A6 | **Prontas.** Fotos de antes e depois entregues ao James |
| 08 | A7, C2, C3, C4 (avaliar cada uma) | A7: A1 e A2. C2: A6. C4: C3 | **Avaliadas.** A7 feita. C2 dispensada. C3 e C4 no branch, sem ok ainda |
| 09 | B3 Chave de assinatura | | **Cancelada** pelo James em 23/12: a chave atual fica |

Se a Conversa 04 crescer, separar: primeiro A5, depois A6 com um assunto por branch.

### Critério para aceitar cada etapa

| Etapa | Pronto quando |
|---|---|
| A1 | 2.000 gravações conferidas em saídas sorteadas, sem erro nem item perdido; saída durante animação e com turno longo; salvar, fechar, abrir e comparar; celular do James |
| A2 | As 5 situações da seção 4.1 passam, sem item sumido nem dobrado; tempo igual antes e depois; 6 partidas seguidas do Invocador sem queda; teste permanente |
| A3 | 100.000 buscas certas; labirintos; destino inalcançável; origem igual ao destino; tabela trocada no meio sempre termina e nunca devolve caminho quebrado |
| A4 | Nenhuma decisão com o turno andando; jogo travado e memória cheia ficam vermelhos; download recusado tem nome próprio; uma noite completa com os 11 personagens |
| A5 | 3.000 testes sem alarme falso; os 6 defeitos de propósito acusados; sem lugar livre, falha explícita |
| A6 | Os 9 defeitos de propósito acusados; 20 execuções seguidas sem alarme falso; zero testes executados conta como falha |
| B1 | Teste vermelho, pacote errado, assinatura errada e falha de envio são barrados em ensaio, com a versão atual ainda disponível; versão válida passa |
| B2 | Envio direto sem teste é recusado; `tools/ciclo.sh` continua funcionando |
| C1 | Links de todas as páginas conferidos; item criado pela receita passa na checagem de idiomas; `scripts/check.sh` roda no GitHub |
| D1 | Os dois talentos aparecem, gastam ponto e funcionam; nenhum outro some; prévia aprovada |
| E1 | Cada texto bate com o valor medido; imagens de antes e depois aprovadas |
| A7 | Só se houver ganho comprovado: nenhum passo com o turno andando em 5.000 |
| C2 | Os 58 números com os mesmos dados antes e depois |
| C3 | APK e PC montam; pacote e assinatura iguais; duas mudanças separadas |
| C4 | Peças de 16 KB; todos os andares; partida longa no celular do James |

## 7 a 9. Alterações, arquivos e commits

| Conversa | Branch | Arquivos | Commits |
|---|---|---|---|
| 00 | `claude/project-thread-rxqm8w` | Só documentos: este, `docs/transferencias/` e os índices | Ver `git log origin/main..` no branch |
| 01 | `claude/project-thread-qxl8ox`, a partir do anterior | Jogo: `actors/Actor.java`, `scenes/GameScene.java`, `windows/WndGame.java`. Testes: `james/testes/SaveCheck.java` (novo), `james/testes/AutoTest.java` (1 linha), `HoldTurnsTest.kt` (novo) | Ver `git log origin/claude/project-thread-rxqm8w..` no branch |
| 02 | `claude/project-thread-7lb3ux`, a partir do anterior | Jogo: `james/PactCopy.java` (1 linha), `SPD-classes/.../PathFinder.java` (1 condição). Testes: `james/testes/CopyCheck.java` e `PathFinderTest.kt` (novos), `AutoTest.java` (1 linha) | "A2: ..." e "A3: ...", separados para dar para desfazer um só |
| 03 | `claude/project-thread-37tb17`, a partir do `main` | Robô: `Explorador.java`, `jogador.yml`, `tools/jogador_resumo.py`, `tools/jogador_situacao.py` (novo). Jogo: `actors/Actor.java` (1 consulta) e `desktop/build.gradle` (só no teste). `scripts/check.sh` | "A4: ..." |
| 04 | `claude/project-thread-dchox9`, a partir do `main` | Só testes: `WandOfFrost.java` (`selfTest`), `PowerCheck.java`, `ReopenCheck.java` e `PowerTableTest.kt` (novos), `AutoTest.java`, `core/build.gradle` | "A5: ..." e "A6: ..." |
| 05 | `claude/project-thread-co70gi`, a partir do `main` | Só automação: `apk.yml`, `teste.yml`, `tools/publicar.py`, `tools/repete-download.sh` e `tools/ensaio_publicacao.sh` (novos), `tools/ciclo.sh`, `scripts/check.sh`, `docs/protecao-main.json` | "B1: ..." |
| 06 | `claude/project-thread-a4ehcr`, a partir do `main` | Só documentos e checagem: `regras-tecnicas.md`, `indice-james.md` e `tools/docs_check.py` (novos), `scripts/check.sh`, `tools/novo-item.py`, páginas corrigidas | "C1: ..." |
| 07 | `claude/project-thread-ql24nt`, a partir do `main` | D1: `Talent.java`, `TalentTierTest.kt` (novo). E1: `Fists.java`, `ArcaneBow.java`, `WndSettings.java`, textos nos dois idiomas. Testes: `PowerCheck.java`, `TextShow.java` (novo), `AutoTest.java` | "D1: ..." e "E1: ...", separados para dar para desfazer um só |
| 08 | `claude/project-thread-1amcrt`, a partir do `main` | A7: `PactCopy.java`, `SummonerPowers.java`. Testes: `PowerCheck.java`, `PowerTableTest.kt`. **Só no branch:** C3 e C4 (`build.gradle` de cada módulo, `settings.gradle`, `gradle.properties`, `gradle-wrapper.properties`, `AndroidLauncher.java`, 4 `sort`) | "A7: ..." no `main`; "C3 parte 1", "C3 parte 2", "C3: Android antigo" e "C4: ..." só no branch |

## 10 e 11. Testes

| Conversa | Teste | Resultado |
|---|---|---|
| 00 | `scripts/check.sh` | Passou |
| 00 | Encaixe dos 5 patches de ensaio no `main` | Todos encaixam |
| 01 | Jogo de hoje, robô acelerado, 3.500 saídas sorteadas | 6 exceções e 5 gravações erradas em 2.868 conferidas |
| 01 | Com o conserto, 5.300 saídas (2.100 + 2.150 + 1.050) | 0 exceção, 0 item perdido ou dobrado; 5.209 gravações iguais à memória, letra por letra |
| 01 | Turno longo forçado (2,5 s) | 91 saídas passaram do limite: nenhuma tocou na gravação anterior; pior saída 1,6 s |
| 01 | "Menu principal" e Continuar, 160 vezes (126 com o turno andando) | 160 iguais, 17.609 coisas comparadas |
| 01 | Fechar o programa no meio do turno e abrir de novo, 3 vezes | 3 iguais |
| 01 | Teste rápido do jogo e `HoldTurnsTest` | Ver [ETAPA_A1](transferencias/ETAPA_A1.md) |
| 02 | As 5 situações da entrega, sem conserto, com A2, com A3 e com as duas | Sem conserto: 5 de 5 fecham o jogo. Com A2: 5 de 5 passam |
| 02 | Entregas repetidas com conferência de cada item | Sem conserto fecha em até 36 entregas. Com A2: 1.678 entregas, 0 item sumido ou dobrado |
| 02 | 100.000 buscas em 4.000 mapas, antes e depois | Caminhos idênticos |
| 02 | Tabela trocada no meio da busca | Antes: não termina. Depois: mais de 126.000 buscas por ensaio, todas terminam, nenhuma atravessa parede, memória estável |
| 02 | Robô com o Invocador, 3 partidas de 4 minutos | 44 entregas, 0 queda |
| 03 | Mexidas do robô com o turno andando, contadas numa cópia | Antes: 393 em 6.000. Depois: 0 em 13.000 |
| 03 | 8 falhas forçadas | Antes: 3 saíam verdes. Depois: as 8 com o nome certo |
| 03 | Registros reais das noites de 19 a 23/12 lidos de novo | As noites estragadas saem como erro do robô ou memória cheia |
| 03 | Rodada no GitHub com 3 personagens, 5 minutos | Invocador, Caçadora e Guerreiro concluídas, "RODADA COMPLETA: 3 de 3" (antes da troca de lugar com o aliado, que passou no teste rápido e nas partidas locais) |
| 04 | Varinha de gelo em todos os andares | 4.004 testes, 0 alarme falso; os 6 defeitos de propósito acusados |
| 04 | 41 poderes e 18 cajados (3 e 4 cargas) medidos; 47 coisas comparadas ao salvar e abrir | Tudo igual aos valores de hoje |
| 04 | Os 9 defeitos de propósito, e mais 3 na gravação | Todos acusados |
| 04 | Repetição seguida das medidas | 20 seguidas, 0 alarme falso |
| 04 | Nenhum teste executado | Vermelho nos dois testes |
| 05 | Publicação de mentira, com queda em cada chamada ao GitHub | 307 casos: depois do reparo, o release nunca ficou sem arquivo |
| 05 | Ensaio no GitHub, em release separado | Teste vermelho, pacote errado, assinatura errada e envio que falha: barrados, com o arquivo atual no ar. Versão boa passou. `latest` intocado |
| 06 | Links de todas as páginas e índice de `james/` | Tudo certo; link quebrado e arquivo fora do índice, de propósito, foram acusados |
| 06 | 3 itens criados pela receita, numa cópia | Passam na checagem de idiomas e compilam. Teste rápido: 318 certos, 0 falhas |
| 07 | Todo talento próprio dos 5 personagens novos aparece uma vez, com e sem subclasse; os dois novos gastam ponto, funcionam e voltam ao abrir | Falhava antes da D1, passa depois |
| 07 | Texto de cada poder que bate comparado com o dano medido | 77 medidas certas, texto e dano iguais |
| 08 | Medidas dos poderes sem o conserto dos especiais | 6 falhas: Exército e Cavaleiro soltam o herói antes de cobrar, e a cobrança atrasada cai no poder seguinte |
| 08 | As mesmas medidas com o conserto | 87 certas, 0 falhas |
| 08 | A cópia tentando andar sozinha, partidas do robô | Antes: 4 em cerca de 39.000 tentativas pegaram o turno andando. Depois: 0 em mais de 105.000. Passos por minuto iguais |
| 08 | Descrição de dois poderes trocada de propósito | Passava nos testes; agora fica vermelho |
| 08 | C3 parte 1: APK e PC comparados com os de hoje | Idênticos, arquivo por arquivo |
| 08 | C3 parte 2 e C4: APK e PC montados aqui | Mesmo pacote, assinatura, versão e Android mínimo. C4: peças em 16 KB |
| 08 | Teste rápido do jogo, com o motor de hoje e com o novo | 312 certos com o de hoje, 315 com o novo, 0 falhas (os andares são sorteados) |

Os números da auditoria (1.800 saídas, 3.167 testes da varinha e outros) foram medidos em cópias, por outra conversa. Aqui não foram repetidos.

## 12. Problemas e críticas ao plano

Achados da Conversa 00, **lendo o código**. Nenhum foi reproduzido ainda.

1. **O botão "Menu principal" também salva sem esperar o turno.** `WndGame.java:120` chama `Dungeon.saveAll()` direto pela tela. A auditoria só cita `GameScene.onPause`. A A1 precisa cobrir os dois.
2. **O limite de 500 ms do rascunho não protege quando estoura.** Ele salva de qualquer jeito, o que o James proibiu.
3. **Com animação na tela, esse limite estoura sempre.** O turno espera a animação terminar (`Actor.java:271`), mas quem a move é a tela, que está parada salvando. O rascunho espera meio segundo à toa e salva no mesmo estado da versão que a auditoria descartou por perder 1 item em 1.600 saídas. O resultado de 0 em 1.800 não basta para dizer que uma é melhor que a outra: a diferença cabe no acaso. É preciso achar a causa daquele item.
4. **No celular há um teto de 4 segundos.** O motor libGDX 1.11.0 encerra o aplicativo se a pausa demorar mais (`AndroidGraphics.pause`). Esperar sem limite também perderia a partida.
5. **O aviso do rascunho pode ficar errado.** `Actor.idle` só volta a "ocupado" pela tela. Se a linha dos turnos acordar por interrupção, ela trabalha com o aviso dizendo "parado".
6. **A gravação são dois arquivos** (herói e andar). Cada um é trocado com cópia temporária, mas o par não. Se o Android encerrar o jogo entre os dois, um item pode sumir ou dobrar. É um caso diferente do A1: registrar e avaliar, sem ampliar a etapa por conta própria.
7. **A A2 diminui a brecha, mas sobra um instante** entre `ready()` e `h.busy()`. A Conversa 02 deve medir e dizer se importa.
8. **Falha de download continua acontecendo.** Em 23/12, às 22:08, o teste de `368760b` ficou vermelho por erro 429 do servidor, não pelo jogo. A B1 precisa tratar isso, ou vai barrar versão boa.

### Achados da Conversa 08

- **Exército e Cavaleiro de Osso: o defeito acontece em velocidade normal.** O gesto do herói dura 0,5 s e o efeito das almas 2,85 s. Nesses 2,3 s o herói ficava livre sem ter pago. Corrigido.
- **A7 custou 3 linhas**, porque a A1 já tinha criado a parada dos turnos. Ela também tira o único caso conhecido de duas linhas montando a tabela de caminhos juntas. Não mexer no `PathFinder`.
- **C2 dispensada.** Os testes já travam número, nome, custo, dono, faixa, dano e texto. A ficha mexeria em todos os poderes sem mudar nada no jogo. Ícone trocado ainda não é acusado; aparece na tela.
- **C4 é menos arriscada do que a auditoria dizia.** O que muda no celular: um erro numa tarefa da tela fecha o jogo, em vez de ser engolido. A versão de PC sempre fez isso, e é nela que o robô e os testes jogam. O jogo não usa o agendador do libGDX. A tela cheia foi desligada no motor, e quem cuida dela continua sendo o jogo.
- **C4 não traz ganho no Poco F3.** Só importa em celular com memória em blocos de 16 KB, que só existe do Android 15 em diante.

### Achados da Conversa 07

- **Por que o texto mostrava dano menor:** ele esquecia os bônus. No Invocador medido na auditoria, os 25% do Necromante. No Besteiro, a força que sobra e, do nível 30 em diante, a distância.
- **Novo, não mexido: no Besteiro e no Contra-Ataque, o bônus de dano dos talentos entra duas vezes** (em `bowDamage` ou `counter`, e de novo em `Char.damage`). Olho Afiado promete +24% com 2 pontos e dá cerca de +54% nos poderes. O texto mostra o valor real. Mudar é equilíbrio: decisão do James.
- **Nenhuma opção da aba de conexão funcionava,** nem a de atualizações: ninguém chama essas buscas. A aba inteira saiu. O botão de atualizar o jogo é outra coisa e não mudou. Os módulos `services` ficam.
- O aviso de idioma incompleto da tela de título abria a aba de som; agora abre a de idiomas.

### Achados da Conversa 06

- **Arquivo novo em `james/` sem linha no índice deixa a checagem vermelha.** De propósito: é o que impede o índice de envelhecer.
- **As regras técnicas estão num lugar só:** [notas/regras-tecnicas.md](notas/regras-tecnicas.md).
- **Continua sem conferência no GitHub:** funções que o Android antigo não tem. Há 4 `sort` assim no jogo (só afetam Android 4.4 a 6). Avaliar na C3.

### Achados da Conversa 05

- **Item 8 resolvido:** download recusado repete sozinho; erro de compilação ou de teste não.
- **Resta cerca de 1 segundo sem arquivo na troca de nome.** O GitHub não troca dois arquivos de uma vez. Se ele cair bem nesse instante, um passo final repõe o arquivo anterior; se continuar fora, a próxima publicação repõe.
- **A versão de PC agora segura a do celular**, e o contrário também: as duas saem juntas ou nenhuma sai.
- **Os vermelhos recentes que abri (6) vieram de duas causas já tratadas:** varinha de gelo (A5) e download recusado.

### Achados da Conversa 04

- **Cavaleiro de Osso e Exército devolvem a vez ao herói antes de cobrar a energia**, durante a animação. Visto no ensaio acelerado; em velocidade normal não foi medido. Não foi mexido. Avaliar junto com a A7.
- **E1:** o texto das formas animais fala em "metade ao trocar de animal", mas virar custa 1.
- **Mudou um valor de propósito? Mude no teste junto** (`PowerCheck.java` ou `PowerTableTest.kt`), senão o GitHub fica vermelho. Vale para a D1 e a E1.

### Respostas da Conversa 03

- **O Invocador que não chegou ao fim no `8bbwr3` foi memória cheia**, logo depois de uma entrega. Combina com a A3, mas o registro não mostra o lugar.
- **O robô preso em Carn Dubh era o esqueleto do Necromante na passagem.** Corrigido no robô: ele troca de lugar com o aliado.
- **Uma rodada em 20/12 teve o turno parado por alguns segundos em 6 das 9 partidas jogadas** ("destravou o turno"). Na de 23/12 não apareceu. O motivo não foi achado. Se voltar, a partida sai como "jogo travado".

### Respostas da Conversa 02

- **Item 7, o instante que sobra: não precisa de conserto agora.** Dura cerca de 0,05 milésimo de segundo (pior: 5). A cópia consegue começar um passo nele quando o herói chega andando, mas em nenhuma das entregas medidas isso perdeu item ou fechou o jogo, nem alargando o instante para 20 milésimos. Fechar de vez exigiria mexer em `Hero.actInteract`.
- **A parada sugerida para a A3 não bastava.** Só com `mins == s`, 720 de 137.017 buscas (0,5%) devolveram caminho por dentro de parede, quando a outra linha usava um mapa com outras paredes. A condição final também recusa casa bloqueada.
- **Novo, não corrigido: a montagem da tabela também pode fechar o jogo.** Com as duas linhas montando a tabela ao mesmo tempo, a fila estoura (`ArrayIndexOutOfBoundsException` em `buildDistanceMap`). No ensaio extremo, em 4% das buscas. Nunca visto numa partida. A A2 tira o caso mais comum. Avaliar junto com a A7.
- **`claude/project-thread-8bbwr3`:** a cópia de listas em `Item.java` não faz mais falta para a entrega (a A2 trata a causa). A espera maior pelo Maven fica para a Conversa 03. A falha daquele branch foi o robô com o Invocador que não chegou ao fim em 17 minutos; o motivo não aparece no registro que deu para ler.

### Respostas da Conversa 01

- **Itens 1 a 5: resolvidos no branch.** O item perdido em 1.600 saídas vinha do aviso "esperando animação", que continuava ligado depois de a animação acabar. Medido: em 34 de 517 saídas com esse aviso, alguém agiu durante a gravação.
- **Item 4, correção:** o limite de 4 segundos do libGDX termina quando a pausa *começa*, não quando ela acaba (`AndroidGraphics.onDrawFrame`). O limite que sobra é o do próprio Android, de cerca de 5 segundos. A espera ficou em 1,5 segundo.
- **Item 6 continua aberto.** Os dois arquivos ainda são trocados um depois do outro. Se o Android encerrar o jogo entre as duas trocas, o herói e o andar ficam de momentos diferentes. Não foi reproduzido. Precisa de ok do James para virar etapa.
- **Novo, sem gravidade conhecida:** `CursedWand` (efeito raro da varinha amaldiçoada) grava a partida no meio da própria ação. Quem grava é quem está agindo, então não é o defeito da A1. Não foi mexido.

## 13. Decisões do James

- Uma conversa por etapa; a seguinte só começa depois do relatório da anterior.
- Pode analisar, criar branch, implementar e testar. **Junção no `main`, publicação, troca de chave e ação sem volta: só com ok explícito.**
- Não aceitar espera que salva com o turno ainda ativo.
- O custo mínimo de qualquer poder é 1 de energia. Na E1 muda o texto, não o valor.
- D1 e E1 precisavam de prévia aprovada. Em 23/12, por voz, logo depois de ouvir a lista com os dois talentos e os textos, o James disse que não quer revisar tudo e que já deixa aprovado. Foram publicadas com as fotos entregues junto.
- A1: aprovada para o `main` em 23/12. O teste no celular fica para depois da atualização.
- Celular do James: Poco F3, com a versão mais nova que ele recebeu. O último Android oficial do modelo é o 13, segundo sites de tecnologia; o número no aparelho não foi conferido. Incluir o Android 13 nos testes, mesmo fora das 3 versões mais novas.
- Conferir o jogo nas 3 versões mais novas do Android. O mínimo 4.4 continua.
- **A chave de assinatura fica como está** (23/12). A B3 saiu do plano; não propor de novo. A B1 continua conferindo se o APK saiu com a chave atual.
- Não dividir `james/`, `StaffSpecial` nem `BossKinds`; não apagar poderes nem `services`.
- **Publicar sem perguntar a cada etapa** (23/12, por voz): cada etapa vai ao `main` quando passar nos testes. Consultar só se algo ameaçar mods, assinatura ou publicação, ou se só ele puder resolver.
- **Testes rápidos do mais importante em cada etapa** (23/12, por voz); o teste longo é um só, geral, na revisão dele em 24/12. Lista abaixo.
- **A proteção do `main` (B2) foi dispensada** (24/12: "Não quero fazer isso"). Não propor de novo. A B1 continua valendo.
- **C3 e C4: depois do teste geral** (24/12, no cartão de decisão).
- **A partida atual dele pode se perder** (23/12, por voz). Isso não autoriza estragar a gravação: ela continua tendo teste.

### Para o teste geral de 24/12

- A1: sair e voltar no celular (Poco F3), no meio de luta, com Home, tela bloqueada e Menu principal.
- A2: 6 partidas longas do Invocador (15 minutos ou mais) sem queda; no celular, pegar itens com a cópia várias vezes.
- A3: partida longa com muitos inimigos; procurar em `erros.txt` por `buildDistanceMap`.
- A4: rodada completa do `jogador.yml` com os 11 personagens (120 minutos); precisa abrir com "RODADA COMPLETA".
- A5 e A6: nada no celular. Na rodada completa, o teste de todos os andares (`tools/ciclo.sh completo`) precisa terminar verde.
- C1: nada.
- D1 e E1: no celular, abrir Ajustes e ver as abas; ver as fotos e dizer se algo fica diferente.
- B1: nada no celular, além de o botão de atualizar trazer a versão nova normalmente.
- A7: no celular, com o Invocador: usar Exército ou Cavaleiro de Osso e conferir que o herói só anda quando os aliados estão de pé e que a energia desce na hora.
- C3 e C4: só depois do ok. A C4 pede uma partida longa no celular: som, toque, botão Voltar, tela cheia ligada e desligada, girar a tela, Home e voltar, escrever o nome de uma partida.

**Ordem sugerida**
1. **Feito em 24/12, na versão 855: 137 andares sem falha e rodada do robô completa, 11 de 11.** No GitHub, sem o James: rodada completa do `jogador.yml` (cerca de 2 horas) e `tools/ciclo.sh completo` (137 andares).
2. No celular, 20 a 30 minutos, com o Invocador: atualizar pelo botão, os itens da A1, A2 e A7, e abrir Ajustes.
3. Ler `erros.txt` se algo fechar. Resultado vermelho vira conserto antes de novidade.

## 14. Decisões pendentes

| Decisão | Quando | Recomendação |
|---|---|---|
| Como validar a A1 no celular, já que o James não quer baixar APK de teste? | Agora | Depois dos testes, juntar no `main` com o ok dele e conferir no jogo normal |
| Besteiro: o bônus dos talentos vale em dobro nos poderes. Fica assim? | Quando mexer no equilíbrio | Deixar como está até a revisão: tirar enfraquece o Besteiro |
| C3 parte 1, limpeza da montagem | Quando quiser | Sim: o APK sai idêntico |
| C3 parte 2 e C4, motor gráfico novo | Depois do teste geral, com o celular à mão | Sim, mas sem pressa. As duas juntas: a parte 2 só existe por causa da C4 |

## 15. Riscos conhecidos

- **Todo envio ao `main` gera e publica uma versão, até de documento.** Junte os documentos no mesmo envio da etapa.
- **Quem começar pelo `main` não verá estes documentos.** Cada conversa parte do branch da anterior enquanto não houver junção.
- Nome de classe, número de poder e nome de personagem são gravados na partida. Não mudar.
- A chave de assinatura é pública. O James conhece e decidiu manter.
- Nada da auditoria foi testado em celular.
- Prova de conserto só vale se o mesmo ensaio **falhar antes** dele. Em velocidade normal o defeito da A1 não apareceu em 900 saídas; é preciso o robô acelerado.

## 16. Próxima etapa

O plano acabou. Agora: o teste geral da seção 13 e as decisões da seção 14. Como publicar a C3 e a C4: [ETAPA_08.md](transferencias/ETAPA_08.md).
Transferências: [ETAPA_00.md](transferencias/ETAPA_00.md), [ETAPA_A1.md](transferencias/ETAPA_A1.md), [ETAPA_A2_A3.md](transferencias/ETAPA_A2_A3.md), [ETAPA_A4.md](transferencias/ETAPA_A4.md), [ETAPA_A5_A6.md](transferencias/ETAPA_A5_A6.md), [ETAPA_B1_B2.md](transferencias/ETAPA_B1_B2.md), [ETAPA_C1.md](transferencias/ETAPA_C1.md), [ETAPA_D1_E1.md](transferencias/ETAPA_D1_E1.md), [ETAPA_08.md](transferencias/ETAPA_08.md).
