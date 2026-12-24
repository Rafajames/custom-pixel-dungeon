# PROMPT DE CONTINUIDADE PARA A PRÓXIMA CONVERSA

Copie tudo abaixo da linha.

---

CONVERSA 08: MELHORIAS ESTRUTURAIS (avaliar A7, C2, C3 e C4)

Projeto: Custom Pixel Dungeon, repositório `Rafajames/custom-pixel-dungeon`. **Avaliar cada uma, sem implementar por conta própria.** O resultado é um relatório curto: vale a pena, quanto custa, qual o risco e em que ordem.

**Estado atual**

- A1 a A6, B1, C1, D1 e E1 prontas. Confira no `main`: `git log origin/main --oneline`. B3 foi cancelada pelo James.
- B2 (proteção do `main`) depende do James: `gh api repos/Rafajames/custom-pixel-dungeon/rules/branches/main`. Lista vazia quer dizer desligada.

**Leia antes, nesta ordem**

1. `docs/notas/regras-tecnicas.md` e `docs/notas/indice-james.md`.
2. `docs/IMPLEMENTACAO_AUDITORIA_2.md`, principalmente as seções 12, 13 e 14.
3. A auditoria, https://claude.ai/artifact/S9g5eipJdoepPN54NNa1YL: seções 12, 14 e 17. É um Claude Doc: ler com as ferramentas do Claude Docs.
4. `/mnt/project-files/auditoria2/achados/gradle-assinatura-documentacao.md`.

**A7: a cópia do Invocador só anda com o turno parado**

- A auditoria mediu pouco ganho. Só recomendar se houver benefício comprovado: nenhum passo com o turno andando em 5.000.
- Avaliar junto: a montagem da tabela do `PathFinder` com duas linhas ao mesmo tempo, e o Cavaleiro de Osso e o Exército, que soltam o herói antes de cobrar a energia.

**C2: ficha de dados dos poderes**

- Só os dados, nunca a ação. A classe `Fists`, os 58 números, nomes, custos e textos ficam iguais.
- `PowerTableTest` e `PowerCheck` já conferem número, nome, custo, dano e texto. Dizer se isso já basta e a ficha pode esperar.

**C3: montagem do APK**, em duas mudanças separadas

1. Limpar as formas antigas sem trocar versão (inclui o `ios` do `settings.gradle`).
2. AGP 8.13 com Gradle 8.14.3. Android 4.4 continua. Avaliar também os 4 `sort` que fecham o jogo no Android 4.4 a 6.

**C4: libGDX 1.13.1**, só depois da C3

- Motivo: celulares com memória em blocos de 16 KB. Risco alto: desde a 1.13.0, erro em tarefa agendada fecha o jogo; desde a 1.12.0, a tela cheia vem ligada.
- Precisa de partida no celular do James (Poco F3) antes de valer.

**Como o James quer**

- Testes rápidos do mais importante. O teste longo é um só, na revisão dele.
- Consultar se algo ameaçar mods, assinatura ou publicação. **C3 e C4 mexem na montagem do APK: não levar ao `main` sem o ok dele a cada uma.** O ok geral de 23/12 não resolve isso.
- Resposta em português simples, sem código.

**Limites**

- Não dividir `james/`, `StaffSpecial` nem `BossKinds`. Não mudar a chave, o pacote, o nome do APK nem o release.
- Uma atualização por vez. Ensaios numa cópia, com Java 17 para o APK (`docs/TESTES.md`).

**Ao terminar**

1. Atualize `docs/IMPLEMENTACAO_AUDITORIA_2.md` e crie `docs/transferencias/ETAPA_08.md`.
2. Entregue ao James uma recomendação por item. É a última conversa do plano: junte também a lista do teste geral (seção 13).
