# PROMPT DE CONTINUIDADE PARA A PRÓXIMA CONVERSA

Copie tudo abaixo da linha.

---

CONVERSA 02: ESTABILIDADE, INVOCADOR E BUSCA DE CAMINHO (etapas A2 e A3)

Projeto: Custom Pixel Dungeon, repositório `Rafajames/custom-pixel-dungeon`. Faça **somente A2 e A3**, em commits separados. Não comece A4 nem outra etapa.

**Estado atual**

- `main` em `1864155` (Tiro Espiritual da Caçadora), sem nada da implementação. Já está juntado ao branch da A1. Confira se mudou.
- A A1 está pronta no branch `claude/project-thread-qxl8ox`, fora do `main`, esperando o celular e o ok do James. Crie o seu branch a partir dele. Se o `main` tiver avançado, junte-o ao seu branch.

**Leia antes, nesta ordem**

1. `docs/IMPLEMENTACAO_AUDITORIA_2.md`, inteiro. Seção 12, item 7, fala da A2.
2. `docs/transferencias/ETAPA_A1.md`.
3. A auditoria, https://claude.ai/artifact/S9g5eipJdoepPN54NNa1YL: seções 4.1, 4.2, 7.2, 7.3 e as etapas A2 e A3 da 17.
4. `/mnt/project-files/auditoria2/LEIA-PRIMEIRO.md` e, para compilar e rodar, `/mnt/project-files/implementacao-auditoria2/ensaios-a1/`.
5. Código: `james/PactCopy.java` (`interact`), `actors/hero/Hero.java` (`actInteract`), `SPD-classes/.../utils/PathFinder.java` (`find`, `getStep`, `getStepBack`).

**A2: entrega da cópia**

- Problema: `Hero.actInteract` chama `ready()` antes de `interact()`. O herói fica livre enquanto a cópia ainda entrega os itens.
- Conserto proposto: `h.busy()` no começo de `PactCopy.interact`. Sem mudanças a mais.
- Sobra um instante entre `ready()` e `h.busy()`. Meça se ele importa e diga o resultado.
- Primeiro reproduza as 5 situações da seção 4.1, com `ensaios/cena-entrega-da-copia.patch` e `ensaios/detector-entregas.patch`.
- Critérios: as 5 situações passam; nenhum item some nem dobra; mochila e baús funcionam; a entrega termina; tempo igual antes e depois; 6 partidas seguidas do Invocador sem queda; teste permanente.

**A3: busca de caminho**

- Problema: a tabela de distâncias é dividida entre as duas linhas de execução. Se muda no meio, `find` pode nunca terminar e encher a memória.
- Conserto proposto: `if (mins == s) return null;`. Confirme que combina com o código atual e que quem chama `find` aceita `null`.
- **Não** usar limite fixo de passos. Escrever nas notas que isso encerra a busca, mas não tira a causa.
- Critérios: 100.000 buscas; mapas sorteados; labirintos; destino inalcançável; origem igual ao destino; tabela trocada no meio. Sempre termina, nunca devolve caminho quebrado, memória estável. Resultado igual ao de antes quando ninguém mexe na tabela.

**O que a A1 já oferece**

- `Actor.holdTurns(ms)` e `Actor.releaseTurns()` param os turnos entre duas ações. Não use para a A2 sem necessidade: o conserto proposto é menor.
- Nunca chame `holdTurns` segurando a trava da `GameScene`.
- Todo ensaio precisa **falhar antes** do conserto. Testes permanentes: regra em `core/src/test`, jogo em `james/testes`.

**Limites**

- Sem junção no `main`, publicação ou mudança de assinatura sem ok explícito do James.
- Não juntar `claude/project-thread-8bbwr3` (trata o sintoma da A2, avaliar na Conversa 03).
- Não mudar equilíbrio, nomes de classe nem formato da gravação.
- Responder ao James em português simples, sem código.

**Pendências do James**

- Qual é o celular e a versão do Android.
- Ok para juntar a A1 no `main` e conferir no jogo normal.
- Se o risco dos dois arquivos de gravação vira uma etapa (seção 12, item 6).

**Ao terminar**

1. Atualize `docs/IMPLEMENTACAO_AUDITORIA_2.md`.
2. Crie `docs/transferencias/ETAPA_A2_A3.md` com o relatório de encerramento.
3. Crie `docs/transferencias/PROMPT_CONVERSA_03.md` (A4).
4. Rode `bash scripts/check.sh` e envie o branch.
