# PROMPT DE CONTINUIDADE PARA A PRÓXIMA CONVERSA

Copie tudo abaixo da linha.

---

CONVERSA 07: TALENTOS ESCONDIDOS, TEXTOS E OPÇÕES (etapas D1 e E1)

Projeto: Custom Pixel Dungeon, repositório `Rafajames/custom-pixel-dungeon`. Faça **só a D1 e a E1**, em commits separados.

**Estado atual**

- A1 a A6, B1 e C1 estão no `main`. Comece do `main`.
- B2 (proteção do `main`) depende do James. Confira com `gh api repos/Rafajames/custom-pixel-dungeon/rules/branches/main`: lista vazia quer dizer desligada. Não segura esta conversa.

**Leia antes, nesta ordem**

1. `docs/notas/regras-tecnicas.md` e `docs/notas/indice-james.md`.
2. `docs/IMPLEMENTACAO_AUDITORIA_2.md`, principalmente as seções 5, 12, 13 e 15.
3. `docs/notas/poderes-talentos.md`, `docs/notas/idiomas.md`, `docs/notas/personagens/espectral.md` e `invocador.md`.
4. A auditoria, https://claude.ai/artifact/S9g5eipJdoepPN54NNa1YL: seção 17, etapas D1 e E1. É um Claude Doc: ler com as ferramentas do Claude Docs.
5. `/mnt/project-files/auditoria2/achados/testes-classes-pasta.md`, seção 4 (valores medidos), e `codigo-morto.md`, seções 4 e 9.

**D1: dois talentos que nunca aparecem**

- Espírito Vingativo (`SP_VENGEFUL`, Espectral) e Mestre dos Pactos (`SU_MASTERY`, Invocador) são o quinto talento da faixa 2, e `Talent.limitTier` corta o quinto.
- Passar os dois para a **faixa 3**, como o Último Assalto do Lutador (`FT_LAST_ROUND`), em `Talent.initClassTalents`. Não aumentar o limite de 4. O James deixou essa escolha com o Claude (24/12).
- Conferir: aparecem, gastam ponto, funcionam, e nenhum outro talento some, com e sem subclasse. Salvar e abrir com ponto gasto.
- Os dois aumentam o dano dos poderes: medir antes e depois e dizer ao James quanto.

**E1: textos e opções** (muda o texto, nunca o valor)

- O mínimo de qualquer poder é 1 de energia. Tiro Perfurante, Virote de Gelo e Marca do Caçador dizem só "1 virote"; as formas animais falam em "metade ao trocar de animal", mas custam 1.
- Dez poderes mostram dano máximo menor que o real, e Espinhos de Lava não mostra dano. A causa não foi confirmada: achar antes de mudar o texto.
- O Guarda Fantasma mostra `ghostlyguard.death_yell` ao morrer: em `assets/mobs/ghostlyguard.json` a fala está ligada, mas falta o texto. Dar uma fala nos dois idiomas ou desligar.
- Ajustes: as opções "notícias" e "WiFi" não fazem nada (`WndSettings`, `DataTab`). Conferir no código e esconder. Não remover os módulos `services`.

**Prévia: as duas etapas precisam dela**

- D1: imagem da árvore de talentos dos dois personagens. E1: antes e depois de cada tela mudada. Imagens tiradas do jogo de verdade, dizendo que são do jogo.
- Juntar tudo em um envio só ao James. **Não levar ao `main` antes do ok dele** às imagens.

**Como o James quer (23/12, por voz)**

- Testes rápidos do mais importante, sem pular. O teste longo é um só, na revisão dele.
- Consultar se algo ameaçar mods, assinatura ou publicação, ou se só ele puder resolver.
- Resposta em português simples, sem código.

**Limites**

- Não mudar dano, energia nem comportamento. Não mexer no Clérigo. Não mudar número de poder nem nome de classe.
- Mudou um valor da tabela de propósito? Mude no teste junto (`PowerTableTest.kt`, `PowerCheck.java`).
- Arquivo novo em `james/` precisa de uma linha em `docs/notas/indice-james.md`, senão a checagem fica vermelha.
- Não religar a rodada da madrugada do `jogador.yml`. Não atualizar Gradle, Kotlin nem bibliotecas.

**Como publicar, depois do ok**

- Junte o `main` atual, rode `bash scripts/check.sh` e depois `bash tools/ciclo.sh rapido publicar` em segundo plano (uns 10 minutos). Só vale como publicado se terminar com "PUBLICADO (build=N)". Se não sair: `docs/notas/publicacao-ci.md`.

**Ao terminar**

1. Anote no `docs/CHANGELOG.md` o que o jogador vai notar.
2. Atualize `docs/IMPLEMENTACAO_AUDITORIA_2.md` e as notas dos personagens.
3. Crie `docs/transferencias/ETAPA_D1_E1.md` e `docs/transferencias/PROMPT_CONVERSA_08.md` (A7, C2, C3 e C4: avaliar cada uma, sem implementar por conta própria).
