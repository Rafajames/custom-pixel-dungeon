# Testes

## Ambiente
- Sessão de trabalho (Linux na nuvem): Java 21 e Gradle 8.14 instalados, mas **sem acesso ao Maven Central
  nem ao Google Maven** (bloqueio de rede). Por isso nenhum build local foi possível.
- Validação feita no **GitHub Actions** (`ubuntu-latest`, Temurin 17, workflow `APK`), que roda a cada push.

## Comandos (rodados pelo CI)
```
bash gradlew core:test --no-daemon
bash gradlew android:assembleDebug --no-daemon
bash gradlew desktop:release --no-daemon
```

## Resultados

| Item | Resultado | Como |
|---|---|---|
| Compilação Java/Kotlin do `core` com as mudanças | Testado e aprovado | CI |
| Testes unitários (`ArchiverTest`, 5 casos: extração normal, `../`, `../../` dentro de pasta, pasta irmã com mesmo prefixo, `..` que fica dentro) | Testado e aprovado | `core:test` no CI |
| Build Android (APK debug) | Testado e aprovado | `android:assembleDebug` no CI, artefato `apk` |
| Build Desktop (.jar) | Testado e aprovado | `desktop:release` no CI, artefato `desktop` |
| Inicialização do jogo / assets | Não testado | Sem tela nem dispositivo nesta sessão. O workflow `teste.yml` (branch `teste-andares`) faz isso com xvfb. |
| Evolução +II/+III e ação TROCAR dos fragmentos | Não testado jogando | Revisado no código; precisa de um teste manual no celular. |
| Evolução sem encantamento grátis | Não testado jogando | Revisado contra `Weapon.upgrade`/`Armor.upgrade`. |
| Download/atualização de mods pela loja | Não testado de ponta a ponta | Extração coberta pelos testes; troca de pasta revisada no código. |
| Geração de mapas, combate, chefes, saves | Não aplicável a esta etapa | Nada nessas áreas foi alterado; formato de save inalterado. |

## Falhas conhecidas durante a validação
- 1ª execução: Maven Central respondeu HTTP 429 ao runner do GitHub (instabilidade externa).
- 2ª execução: `compileTestKotlin` com alvo Java diferente do `compileTestJava` — corrigido no `core/build.gradle`.
- 3ª execução: tudo aprovado.

## Teste manual sugerido (celular)
1. Desmontar itens até ter 10+ fragmentos → conferir que eles ficam na mochila e que aparece **TROCAR**.
2. Evoluir uma arma sem encantamento duas vezes (+I e +II) → ela deve continuar sem encantamento.
3. Na loja de mods, atualizar um mod com o modo avião ligado no meio → o mod antigo deve continuar instalado.
