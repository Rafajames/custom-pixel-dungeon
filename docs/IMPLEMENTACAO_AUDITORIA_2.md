# Implementação da segunda auditoria: registro oficial

Atualizado na Conversa 00 (23/12/2026, horário de Manaus). Toda conversa lê este arquivo no começo e o atualiza no fim.

**Situação em uma linha:** planejamento pronto, nenhum código do jogo alterado. Próxima: Conversa 01 (A1).

## 1. Objetivo geral

Deixar o jogo mais estável, confiável e fácil de evoluir, sem perder o que já funciona. Uma etapa por conversa,
em passos pequenos, com teste antes e depois.

## 2. Referência

- Auditoria: [Segunda auditoria técnica](https://claude.ai/artifact/S9g5eipJdoepPN54NNa1YL) (20 seções). A primeira auditoria errou a causa das quedas: não usar.
- Material dos ensaios: `/mnt/project-files/auditoria2/` (pasta do projeto, fora do repositório). Começar por `LEIA-PRIMEIRO.md`.
- `ensaios/cinco-consertos-A1-A5.patch` é **rascunho**: tem código só de ensaio (`JAMES_MUT`, `JAMES_SEMPOVOADO`, `selfTestHoje`). Não aplicar inteiro.

## 3. Commit inicial

`main` = `06ce190fb80a52f30ae1d4c17fc272eb8406ea55`, o mesmo da auditoria. Não há commit posterior no `main`.

## 4. Estado do projeto na Conversa 00

| Ponto | Situação conferida |
|---|---|
| `main` | `06ce190`, APK e teste rápido verdes |
| Versão publicada | release `latest`, build 819, `pixel-james.apk` de 31.024.306 bytes |
| Proteção do `main` | Não existe |
| Pedidos de junção (PR) abertos | Nenhum |
| Rascunhos dos consertos | Os 5 patches de ensaio ainda encaixam no `main` (conferido sem aplicar; não foram compilados nesta conversa) |
| Pacote do app instalado | `com.qsr.customspd.indev`. O `CLAUDE.md` e as notas escrevem sem `.indev`: corrigir na C1 |

### Trabalho não integrado (não apagar, não juntar sem ok)

| Branch | O que é | Efeito nas etapas |
|---|---|---|
| `claude/project-thread-5kgllc` | Tiro Espiritual da Caçadora, em andamento em outra conversa | Mexe em `AutoTest`, `SpiritBow` e `MissileSprite`. Não toca nos arquivos de A1 a A3. Cuidado na A6 |
| `claude/project-thread-8bbwr3` | Copia as listas da mochila em `Item.java` e muda esperas do `jogador.yml` | Mexe no mesmo assunto de A2 e A4 e trata o sintoma, não a causa. Avaliar na Conversa 03; não juntar antes |
| `claude/project-thread-pypg5u`, `4wsk62`, `odtkc7`, `2hf42q` | Conteúdo já presente no `main` | Nenhum |
| `claude/project-thread-xrah49`, `27y2ht`, `c7qmsd`, `opxyui`, `oxbuuj`, `claude/previa-lama`, `claude/previa-terra-antiga` | Commits antigos (11 a 21/12) que não estão iguais no `main`. Conteúdo não examinado | Nenhum conhecido. Ficam onde estão |

`relatorio`, `previas` e `jogador-resultados` são gerados pela automação.

## 5 e 6. Etapas

| Conversa | Etapa | Depende de | Situação |
|---|---|---|---|
| 00 | Planejamento | | **Concluída** |
| 01 | A1 Salvamento seguro | | **Próxima** |
| 02 | A2 Entrega da cópia; A3 Busca de caminho | 01, para a ordem ficar rastreável | Pendente |
| 03 | A4 Robô e relatórios | A1 (usa o mesmo aviso de turno parado) | Pendente |
| 04 | A5 Varinha de gelo; A6 Testes que medem | A1, A2 e A3, que viram testes fixos | Pendente |
| 05 | B1 Publicar só com tudo verde; B2 Proteger o `main` | A5. B2 só depois de B1 validada | Pendente |
| 06 | C1 Documentação e índice | Melhor depois de B1, para descrever a trava real | Pendente |
| 07 | D1 Dois talentos; E1 Textos e opções | A6 | Pendente, com prévia |
| 08 | A7, C2, C3, C4 (avaliar cada uma) | A7: A1 e A2. C2: A6. C4: C3 | Pendente |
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

## 10 e 11. Testes

| Conversa | Teste | Resultado |
|---|---|---|
| 00 | `scripts/check.sh` | Passou |
| 00 | Encaixe dos 5 patches de ensaio no `main` | Todos encaixam |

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

## 13. Decisões do James

- Uma conversa por etapa; a seguinte só começa depois do relatório da anterior.
- Pode analisar, criar branch, implementar e testar. **Junção no `main`, publicação, troca de chave e ação sem volta: só com ok explícito.**
- Não aceitar espera que salva com o turno ainda ativo.
- O custo mínimo de qualquer poder é 1 de energia. Na E1 muda o texto, não o valor.
- D1 e E1 precisam de prévia aprovada.
- Conferir o jogo nas 3 versões mais novas do Android. O mínimo 4.4 continua.
- **A chave de assinatura fica como está** (23/12). A B3 saiu do plano; não propor de novo. A B1 continua conferindo se o APK saiu com a chave atual.
- Não dividir `james/`, `StaffSpecial` nem `BossKinds`; não apagar poderes nem `services`.

## 14. Decisões pendentes

| Decisão | Quando | Recomendação |
|---|---|---|
| Qual é o celular e a versão do Android? | Até o fim da Conversa 01 | Só informar |
| Como validar a A1 no celular, já que o James não quer baixar APK de teste? | Fim da Conversa 01 | Depois dos testes, juntar no `main` com o ok dele e conferir no jogo normal |
| Ligar a proteção do `main` (B2) | Conversa 05 | Sim, depois da B1 |

## 15. Riscos conhecidos

- **Todo envio ao `main` gera e publica uma versão, até de documento.** Por isso estes documentos ficam no branch até o James autorizar.
- **Quem começar pelo `main` não verá estes documentos.** Cada conversa parte do branch da anterior enquanto não houver junção.
- Nome de classe, número de poder e nome de personagem são gravados na partida. Não mudar.
- A chave de assinatura é pública. O James conhece e decidiu manter.
- Nada da auditoria foi testado em celular.
- Prova de conserto só vale se o mesmo ensaio **falhar antes** dele. Em velocidade normal o defeito da A1 não apareceu em 900 saídas; é preciso o robô acelerado.

## 16. Próxima etapa

Conversa 01, A1. Texto pronto para copiar: [PROMPT_CONVERSA_01.md](transferencias/PROMPT_CONVERSA_01.md).
Transferência desta conversa: [ETAPA_00.md](transferencias/ETAPA_00.md).
