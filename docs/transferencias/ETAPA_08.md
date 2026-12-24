# Transferência: Conversa 08 (A7, C2, C3 e C4)

| Campo | Resposta |
|---|---|
| ETAPA | Avaliar A7, C2, C3 e C4 |
| STATUS | A7 pronta. C2 dispensada. C3 e C4 aprovadas pelo James em 24/12, depois do teste geral da versão 855 |
| BRANCH | `claude/project-thread-1amcrt`, a partir do `main` `069d003` |
| COMMITS | "A7: ..." foi ao `main` primeiro (versão 855). Depois: "C3 parte 1", "C3 parte 2", "C3: Android antigo" e "C4: ..." |
| REGRESSÕES IDENTIFICADAS | Nenhuma |
| VALIDAÇÃO EM CELULAR | Pendente |
| PRÓXIMA ETAPA | Teste geral: [registro](../IMPLEMENTACAO_AUDITORIA_2.md), seção 13 |

## Recomendação por item

| Item | Vale a pena? | Custo | Risco | Situação |
|---|---|---|---|---|
| A7, cópia só anda com o turno parado | Sim | 3 linhas | Baixo | Feita |
| Especiais do Invocador que soltavam o herói antes de cobrar | Sim, era defeito real | 1 linha | Baixo | Feito |
| C2, ficha dos poderes | Não agora | Alto | Médio | Dispensada; os testes já protegem |
| C3 parte 1, limpeza | Sim | Baixo | Muito baixo: APK idêntico | Aprovada |
| C3 parte 2, AGP 8.13 e Gradle 8.14.3 | Só junto com a C4 | Baixo | Médio | Aprovada |
| 4 `sort` que fecham no Android 4.4 a 6 | Sim | 4 linhas | Muito baixo | Junto da C3 |
| C4, libGDX 1.13.1 | Sim, sem pressa | Baixo, já feito | Médio | Aprovada; falta conferir no celular |

## O que muda na C4
- `gdxVersion` 1.13.1, `compileSdk` 34, `android.useAndroidX=true` e `lwjgl-tinyfd` 3.3.3 (PC, para combinar com o motor). O Android mínimo (4.4) e o alvo (13) não mudam.
- `config.useImmersiveMode = false`: o motor novo ligaria a tela cheia sozinho, por cima do ajuste do jogo.
- O APK cresce 0,8 MB, por causa das peças do AndroidX.
- **Não ir além da 1.13.1** sem decidir o Android mínimo: a 1.13.5 exige o Android 5.

## Como publicar a C3 e a C4 (ok do James em 24/12)
1. Juntar o `main` atual no branch e esperar `build` e `teste` verdes.
2. Actions → APK → Run workflow no branch, com `ensaio` marcado: monta também o PC e ensaia a publicação num release separado.
3. Só a C3 parte 1: levar esse commit sozinho. Tudo: `tools/ciclo.sh completo publicar`.
4. O James atualiza pelo botão e joga a lista da seção 13.
5. **Se der errado:** desfazer o commit da C4 e publicar de novo; o número da versão sobe e o celular aceita.

## Não testado
- Nenhum APK foi aberto em celular ou emulador.
- Ícone de poder trocado por engano não é acusado pelos testes.
