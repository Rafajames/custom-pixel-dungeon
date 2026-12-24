# PROMPT DE CONTINUIDADE PARA A PRÓXIMA CONVERSA

Copie tudo abaixo da linha.

---

CONVERSA 04: TESTES E VARINHA DE GELO (etapas A5 e A6)

Projeto: Custom Pixel Dungeon, repositório `Rafajames/custom-pixel-dungeon`. Faça **a A5 primeiro** e publique. Depois a A6, um assunto por commit. Se a A6 crescer, pare num ponto publicado e escreva o prompt do que faltar.

**Estado atual**

- A1, A2, A3 e A4 estão prontas e com ok do James para o `main`. Comece do `main`; se o commit "A4: ..." ainda não estiver nele, comece de `claude/project-thread-37tb17`.

**Leia antes, nesta ordem**

1. `docs/IMPLEMENTACAO_AUDITORIA_2.md`, principalmente as seções 12 e 13.
2. `docs/transferencias/ETAPA_A4.md` e a parte de testes fixos de `ETAPA_A2_A3.md`.
3. A auditoria, https://claude.ai/artifact/S9g5eipJdoepPN54NNa1YL: seções 8.6, 11 (os 9 defeitos estão na 11.2) e as etapas A5 e A6 da 17. É um Claude Doc: ler com as ferramentas do Claude Docs.
4. `/mnt/project-files/auditoria2/LEIA-PRIMEIRO.md`, `achados/testes-classes-pasta.md` e `ensaios/varinha-de-gelo.patch`.
5. Código: `items/wands/WandOfFrost.java` (`selfTest`), `james/testes/AutoTest.java`, `james/Fists.java`, `james/StaffSpecial.java`, `SaveCheck.java`, `CopyCheck.java`.

**A5: o que fazer**

- O teste da varinha só dá "FALHA" quando não há casa livre em linha reta ao lado do herói. Ele deve procurar um lugar livre no andar, sempre na mesma ordem, longe de itens no chão (poção caída atrapalha o gelo), e testar de verdade.
- Sem lugar no andar inteiro: falha explícita, dizendo que o teste não rodou.
- O rascunho da auditoria está em `ensaios/cinco-consertos-A1-A5.patch`. Tem código só de ensaio (`JAMES_MUT`, `selfTestHoje`, `serveHoje`, `perto`): não aplicar inteiro.
- Pronto quando: 3.000 testes sem alarme falso e os 6 defeitos de propósito acusados.

**A6: o que fazer**

- Testes fixos da tabela dos poderes (nome, texto, custo, dono, disponível) e de medição (dano, cura, energia, duração, efeito), das famílias de `StaffSpecial` com 3 e 4 cargas, e de salvar e abrir.
- `PactCopy`, busca de caminho e salvamento já têm teste fixo (`CopyCheck`, `PathFinderTest`, `SaveCheck`, `HoldTurnsTest`). Complete só o que faltar.
- Pronto quando: os 9 defeitos de propósito acusados; 20 execuções seguidas sem alarme falso; zero testes executados conta como falha.
- Use os valores de hoje como referência. **Não mude equilíbrio para o teste passar.** Texto que não bate com o valor é da E1: anote, não conserte.

**Como o James quer (23/12, por voz)**

- Testes rápidos do mais importante, sem pular. O teste longo é um só, na revisão dele em 24/12.
- Publicar no `main` quando passar, sem perguntar a cada etapa. Junte o `main` atual antes. Um commit por assunto.
- A partida atual dele pode se perder. O teste do salvamento não pode ser pulado.
- Consultar se algo ameaçar mods, assinatura ou publicação. D1 e E1 mudam o que aparece na tela.
- Resposta em português simples, sem código.

**Deixe para o teste geral** (some o seu à lista da seção 13 do registro)

**Limites**

- Não mudar equilíbrio, nomes de classe, números dos poderes, formato da gravação nem o nome do release, do APK ou do `apk.yml`.
- Não religar a rodada da madrugada do `jogador.yml`. A chave de assinatura fica como está.

**Ao terminar**

1. Atualize `docs/IMPLEMENTACAO_AUDITORIA_2.md`.
2. Crie `docs/transferencias/ETAPA_A5_A6.md` e `docs/transferencias/PROMPT_CONVERSA_05.md` (B1 e B2).
3. Rode `bash scripts/check.sh`, envie o branch, espere o GitHub ficar verde e publique.
