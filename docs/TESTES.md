# Testes

## O que roda sozinho a cada envio
| Onde | O que confere |
|---|---|
| `apk.yml`, job `build` | `scripts/check.sh` (textos, links, índice), testes de regra (`core:test`), APK com pacote e assinatura |
| `apk.yml`, job do PC | A versão de Windows monta |
| `teste.yml` | Teste rápido: joga alguns andares e confere itens, poderes, gravação, entrega da cópia e varinhas |

No `main`, a versão só sai com tudo isso verde: [notas/publicacao-ci.md](notas/publicacao-ci.md).

## Testes de regra (`core/src/test/`)
| Teste | Protege |
|---|---|
| `PowerTableTest` | Número, nome, custo e dono de cada poder |
| `HoldTurnsTest` | Os turnos param antes de gravar a partida |
| `PathFinderTest` | A busca de caminho sempre termina e não atravessa parede |
| `RarityTest` | Os graus dos itens |
| `ArchiverTest` | Mod baixado não grava fora da pasta de mods |

Os testes que precisam do jogo aberto ficam em `james/testes/`: lista em [notas/indice-james.md](notas/indice-james.md).

## Pelo botão ou pelo terminal
- `bash scripts/check.sh`: checagem de segundos, sem rede.
- `bash tools/ciclo.sh rapido` testa o branch no GitHub; `completo` joga os 137 andares (mudança em mapas).
- Testar um personagem, inimigo, poder ou chefe: usar a sala de simulação (`docs/notas/sala-simulacao.md`), não montar outra.
- Prévia: Actions → Teste dos andares → Run workflow, campo `vitrine` (nomes no índice). Quadros no branch `relatorio`.

## Montar e testar no computador do Claude
Funciona desde 22/12 para a versão de PC e desde 23/12 para o APK. É opcional: o que vale para publicar é o GitHub.
1. Trabalhar numa **cópia** do repositório, nunca nele. Receita e arquivos em `/mnt/project-files/auditoria2/`, em `LEIA-PRIMEIRO.md`
   (a frase de lá que diz que o APK não monta é anterior a 23/12).
2. A cópia usa o espelho do Google para o Maven, que recusa menos downloads (erro 429).
3. `dados/teste-rapido.sh COPIA SAIDA` roda o teste rápido em 3 a 4 minutos, com tela de mentira (xvfb).
4. Montar APK só com **Java 17**, nunca com o 21 ([motivo](notas/regras-tecnicas.md)). Não há celular nem emulador aqui.

## Partida registrada por personagem (16/12/2026)
- Rodar `teste.yml` com `vitrine=partida`. Os 12 personagens jogam os 137 andares em simulação (golpe comum,
  números reais do jogo, chefes das arenas e das regiões; Yog fica de fora). Resultado no branch `relatorio`:
  linhas `PARTIDA` em `relatorio.txt` e a tabela `partida.csv`.

## Jogador de testes (17/12/2026)
- `jogador.yml` (só pelo botão): cada personagem joga o jogo de verdade pelo `Explorador.java`.
  Resultado no branch `jogador-resultados` (`ultimo/situacao.md` diz como cada partida terminou; `ultimo/resumo.txt`, `ultimo/tudo.csv`, `ultimo/graficos.png`).
- Várias partidas nesta máquina, sem GitHub: `bash tools/jogar_lote.sh SAIDA 71-100 todas "1 2 3"` (instruções no começo do arquivo).
- Teste rápido de um personagem: `teste.yml` com `vitrine=jogador:ARCHER` (20 minutos, resultado no `relatorio`).
- Só um pedaço do jogo: campos `trecho` (`53-78`) e `semente` no botão do `jogador.yml` (ou `JAMES_TRECHO` e `JAMES_SEMENTE`
  aqui). O herói começa crescido e os mapas se repetem para a mesma semente: serve para comparar antes e depois.

## Resultados antigos (histórico, 02/12 a 11/12)
Guardados como registro. Partes falam de coisas que já saíram do jogo, e os limites citados aqui não valem mais.

### Ambiente
- Sessão de trabalho (Linux na nuvem): Java 21 e Gradle 8.14 instalados, mas **sem acesso ao Maven Central
  nem ao Google Maven** (bloqueio de rede). Por isso nenhum build local foi possível.
- Validação feita no **GitHub Actions** (`ubuntu-latest`, Temurin 17, workflow `APK`), que roda a cada push.

### Comandos (rodados pelo CI)
```
bash gradlew core:test --no-daemon
bash gradlew android:assembleDebug --no-daemon
```

### Resultados

| Item | Resultado | Como |
|---|---|---|
| Compilação Java/Kotlin do `core` com as mudanças | Testado e aprovado | CI |
| Testes unitários (`ArchiverTest`, 5 casos: extração normal, `../`, `../../` dentro de pasta, pasta irmã com mesmo prefixo, `..` que fica dentro) | Testado e aprovado | `core:test` no CI |
| Build Android (APK debug) | Testado e aprovado | `android:assembleDebug` no CI, artefato `apk` |
| Build Desktop (.jar) | Não aplicável | Retirado do CI: o jogo é só para celular (passou uma vez antes de ser retirado) |
| Inicialização do jogo / assets | Não testado | Sem tela nem dispositivo nesta sessão. O workflow `teste.yml` (branch `teste-andares`) faz isso com xvfb. |
| Evolução +II/+III e ação TROCAR dos fragmentos | Não testado jogando | Revisado no código; precisa de um teste manual no celular. |
| Evolução sem encantamento grátis | Não testado jogando | Revisado contra `Weapon.upgrade`/`Armor.upgrade`. |
| Download/atualização de mods pela loja | Não testado de ponta a ponta | Extração coberta pelos testes; troca de pasta revisada no código. |
| Geração de mapas, combate, chefes, saves | Não aplicável a esta etapa | Nada nessas áreas foi alterado; formato de save inalterado. |

### Falhas conhecidas durante a validação
- 1ª execução: Maven Central respondeu HTTP 429 ao runner do GitHub (instabilidade externa).
- 2ª execução: `compileTestKotlin` com alvo Java diferente do `compileTestJava` — corrigido no `core/build.gradle`.
- 3ª execução: tudo aprovado.

### 2ª parte (encantamentos do 4.0 e travamentos)
| Item | Resultado |
|---|---|
| Compilação + testes + APK (run 47011116438) | Testado e aprovado no CI |
| Encantamentos/maldições novos em jogo | Não testado jogando |
| Golpe/Explosão Elemental com itens novos | Não testado jogando (corrigido por revisão: era `NullPointerException` certa) |

### 3ª parte
| Item | Resultado |
|---|---|
| Testes unitários (Archiver 5 + Rarity 3) + APK, run 47014562787 | Testado e aprovado |
| Inicialização do jogo e geração dos andares extras 24c–24k, cajados/arcos lendários, forma espectral (`teste.yml`, run 47014900794, xvfb) | Testado e aprovado (nenhuma exceção no log) |
| Aviso de falha na loja de mods | Não testado de ponta a ponta |

### Teste manual sugerido (celular)
1. Desmontar itens até ter 10+ fragmentos → conferir que eles ficam na mochila e que aparece **TROCAR**.
2. Evoluir uma arma sem encantamento duas vezes (+I e +II) → ela deve continuar sem encantamento.
3. Duelista com arma venenosa/dilacerante/sinistra/de cristal → usar o Golpe Elemental (antes travava).
4. Mago com um cajado novo imbuído no Cajado do Mago → usar a Explosão Elemental (antes travava).
5. Na loja de mods, atualizar um mod com o modo avião ligado no meio → o mod antigo deve continuar instalado.

### Correções da auditoria (11/12/2026)
| Item | Resultado |
|---|---|
| Teste completo, 137 andares (run 48820170354) | Testado e aprovado: 143 andares OK, nenhuma falha de jogo |
| Teste rápido com as checagens novas (run 48821149475, 2ª tentativa) | Testado e aprovado: 150 OK, nenhuma FALHA. A 1ª tentativa caiu antes de começar (`temp_tiles_sewers.png` não carregou, falha do computador do GitHub) |
| Escadas depois de voltar no tempo: aldeia → andar 2 → aldeia | Testado e aprovado no teste automático. O bug relatado não se repetiu ali |
| Portal guarda 4t como mais fundo que 4 e 4a | Testado e aprovado |
| Chama azul salva e reaberta | Testado e aprovado |
| Vapor, fogo derrete gelo, água congela e volta, raio na água, poça ácida, onda | Testado e aprovado (chamando as regras direto, sem animação da varinha) |
| Gelo da varinha fora da casa do herói | Testado e aprovado (`WandOfFrost.selfTest` agora testa com o herói dentro da área) |
| Escorregar e o aviso uma vez por trecho, descrição do gelo ao tocar | Não testado jogando |
