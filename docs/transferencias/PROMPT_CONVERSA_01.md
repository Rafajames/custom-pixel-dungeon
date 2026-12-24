# PROMPT DE CONTINUIDADE PARA A PRÓXIMA CONVERSA

Copie tudo abaixo da linha.

---

CONVERSA 01: ESTABILIDADE, SALVAMENTO E TURNOS (etapa A1)

Projeto: Custom Pixel Dungeon, repositório `Rafajames/custom-pixel-dungeon`. Faça **somente a A1**. Não comece A2 nem outra etapa.

**Estado atual**

- `main` em `06ce190`, sem código alterado pela implementação. Confira se mudou.
- Os documentos estão no branch `claude/project-thread-rxqm8w`, ainda não juntado. Crie o seu branch a partir dele, por exemplo `claude/fix-save-race`, ou use o nome que a sua sessão exigir. Se o `main` tiver avançado, junte-o ao seu branch.

**Leia antes, nesta ordem**

1. `docs/IMPLEMENTACAO_AUDITORIA_2.md`, inteiro. A seção 12 corrige o rascunho da auditoria.
2. `docs/transferencias/ETAPA_00.md`.
3. A auditoria, https://claude.ai/artifact/S9g5eipJdoepPN54NNa1YL: seções 7, 9 e a etapa A1 da 17.
4. `/mnt/project-files/auditoria2/LEIA-PRIMEIRO.md` (como compilar e rodar aqui).
5. Código: `scenes/GameScene.java` (`onPause`, `update`, `destroy`, `waitForActorThread`), `actors/Actor.java` (`process`, `fixTime`), `windows/WndGame.java` (linha 120), `Dungeon.java` (`saveAll`), `utils/FileUtils.java` (`bundleToFile`) e `noosa/Game.java` (`pause`).

**Problema**

O jogo salva pela linha da tela enquanto a linha dos turnos ainda mexe na mochila. Com o robô acelerado, a auditoria mediu 13 quedas em 6.150 saídas e 7 itens perdidos em 1.918 gravações conferidas.

**Primeiro, reproduza**

1. Numa cópia fora do repositório, aplique `dados/build-espelho.patch` e `ensaios/detector-sair-do-jogo.patch`. Esse patch já traz um conserto de ensaio no `GameScene`; `JAMES_SAIDA=hoje` mede o jogo sem ele.
2. Os scripts de `ensaios/` têm caminhos fixos de outra sessão: ajuste.
3. Registre a taxa de falha do jogo atual. Se o ensaio não falhar antes do conserto, ele não prova o conserto.

**Responda antes de escrever o conserto**

1. O que acontece quando o turno termina normalmente?
2. E com animação em andamento? O turno espera a animação em `Actor.java:271`, e a animação não anda enquanto a tela está pausada. Salvar nesse ponto é seguro? A auditoria perdeu 1 item em 1.600 saídas numa versão assim: descubra a causa.
3. E quando passa de 500 ms?
4. Ligação recebida, tela bloqueada, aplicativo encerrado em segundo plano, janela fechada no PC: qual caminho do código cada um segue?
5. Que outros lugares chamam `Dungeon.saveAll()` pela tela com o turno andando? `WndGame.java:120` é um candidato certo.

**Requisitos do conserto**

- Nunca salvar enquanto o turno modifica dados. Uma espera que estoura e salva mesmo assim está **proibida**.
- Se o turno não parar a tempo, manter intacta a última gravação válida e registrar o ocorrido. Diga ao James o que se perde nesse caso.
- Caminho a avaliar primeiro: a tela pede a pausa, e a linha dos turnos para no próximo ponto seguro, entre uma ação e outra. Assim o turno longo também para rápido. Confirme que a partida salva nesse ponto abre igual.
- O aviso de "parado" deve ser mudado pela própria linha dos turnos, sob a mesma trava, inclusive quando ela acorda por interrupção.
- Não esperar segurando a trava da cena: o turno precisa dela e tudo trava.
- No Android, a pausa inteira tem de ficar bem abaixo de 4 segundos, ou o motor encerra o aplicativo.
- Não mudar o formato da gravação, nomes de classe nem regras do jogo. Sem código para saves antigos. Menor alteração possível.
- A gravação em dois arquivos (herói e andar) é outro risco. Registre o que descobrir e não amplie a etapa sem ok.

**Critérios de aprovação**

- Pelo menos 2.000 gravações conferidas em saídas sorteadas, com robô acelerado: nenhuma exceção, nenhum item perdido ou dobrado.
- Saída durante animação, com turno longo (forçado acima do limite) e pelo "Menu principal".
- Partida de teste: registrar itens, equipamentos, criaturas, efeitos e personagem; salvar, fechar, abrir e comparar. Abrir sem erro não basta. Na auditoria, 211 de 212 coisas voltavam, e a que faltava era um aviso passageiro.
- Tempo de saída medido: média e pior caso.
- Testes de regra e teste rápido sem falha. Um teste permanente do problema.
- Celular do James: deixar marcado como pendente até ele confirmar.

**Limites**

- Sem junção no `main`, publicação ou mudança de assinatura sem ok explícito do James.
- Não mexer em `claude/project-thread-5kgllc` (Tiro Espiritual) nem juntar `claude/project-thread-8bbwr3`.
- Responder ao James em português simples, sem código.

**Ao terminar**

1. Atualize `docs/IMPLEMENTACAO_AUDITORIA_2.md`.
2. Crie `docs/transferencias/ETAPA_A1.md` com o relatório de encerramento.
3. Crie `docs/transferencias/PROMPT_CONVERSA_02.md` (A2 e A3).
4. Rode `bash scripts/check.sh` e envie o branch.
5. Pergunte ao James qual é o celular e a versão do Android, se ele ainda não disse.
