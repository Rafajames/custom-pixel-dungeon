# Evolução completa — auditoria, comparação e decisões

> **Histórico.** Não descreve o jogo de hoje: a evolução virou a forja única em 16/12, e os branches `apk` e `feature/...` não existem mais.
> Atual: [notas/itens-ferreiro.md](notas/itens-ferreiro.md) e [notas/regras-tecnicas.md](notas/regras-tecnicas.md).

Data: 02/12/2026 · Branch: `feature/complete-game-evolution`

## 1. Diagnóstico inicial do repositório

| Branch | Situação em 02/12/2026 |
|---|---|
| `margarita` | Igual ao upstream do QuasiStellar (último commit 15/08/2025). Nenhuma mudança do James. |
| `stage` | Trabalho até 29/11 (Elemental, bancada, Modo Desafio…). Contida em `apk`. |
| `teste-andares` | Teste automático dos andares. Contida em `apk`. |
| `apk` | Versão publicada no release `latest` pelo CI (02/12). |
| `ccr-315be71a-4dd36l` | A mais nova (03/12 UTC): contém `apk` + seta para a escada e ajustes dos cenários. |
| `relatorio` | Só capturas de tela geradas pelo teste; nada a mesclar. |

Decisão: como `stage`, `apk` e `teste-andares` já estão contidas em `ccr-315be71a-4dd36l`,
ela é a união de "o melhor de cada uma". A branch de trabalho foi criada a partir dela, e não
de `margarita` (que apagaria todo o conteúdo novo). Nenhuma branch foi alterada ou apagada.

## 2. Arquitetura

- **Módulos Gradle:** `SPD-classes` (motor Noosa/watabou), `core` (jogo, ~1050 arquivos Java + ~50 Kotlin),
  `android`, `desktop`, `services` (atualizações/notícias). `ios` é citado no `settings.gradle` mas não é compilado.
- **Versões:** Gradle wrapper 8.5, Android Gradle Plugin 7.4.2, libGDX 1.11.0, Kotlin 1.8.10, Java 17 no CI,
  app `2.1.0-1.0` (código 10). Base: Shattered Pixel Dungeon **2.1.0**.
- **Sistema de mods (Kotlin, `com.qsr.customspd.modding`):** `ModManager` lista pastas em `MODS/`, lê
  `mod_info.json`, guarda a ordem dos mods ativos em `enabled_mods.dat` e resolve cada asset procurando
  primeiro nos mods ativos (`getModdedAssetFilePath`). A loja baixa `Summary.zip` e `<mod>.zip` da pasta
  `store` da branch `apk`. Mods podem trocar sprites, textos, níveis (`LevelScheme`, `DungeonLayout`),
  monstros (`CustomMobScheme`), distribuição de itens e configuração dos heróis (`HeroConfig`).
- **Conteúdo do James (`com.qsr.customspd.james`, ~4.500 linhas):** Lutador (`Fists`), Necromante,
  Elemental e demais personagens, talentos próprios (`ClassTalents`), tesouros (`Treasure`), armas
  exclusivas (`Weapons`), cajados e arcos com raridade (`Staves`, `Bows`, `Rarity`), evolução por peças
  iguais (`Evolution`), bancada de desmonte (`SalvageBench`, `Fragments`), 61 andares com cenários de
  outros mods, vida infinita/atalhos (`Cheats`, em Ajustes > Modo James), bússola da escada, atualizador e teste automático.
- **Saves:** os campos novos dos itens (`james_evolution`, `james_rarity`) são gravados em `Item.storeInBundle`;
  buffs com estado têm `storeInBundle` próprio. Nada nesta etapa muda o formato do save.

## 3. Problemas encontrados

| # | Área | Problema | Gravidade | Situação |
|---|---|---|---|---|
| 1 | Evolução | +II pede 10 fragmentos e +III pede 20, mas `Fragments.give` trocava automaticamente cada 10 por Pergaminho de Melhoria — o jogador nunca juntava 10, então +II e +III eram **impossíveis**. | Essencial | Corrigido |
| 2 | Evolução | Usava `upgrade(true)`, que no código do Shattered **sorteia um encantamento/glifo grátis** quando a peça não tem. O comentário dizia que a intenção era só manter. | Alta | Corrigido |
| 3 | Mods / segurança | `Archiver.unzip` aceitava entradas `../` (Zip Slip): um zip da loja podia gravar arquivos fora de `MODS/`. | Essencial | Corrigido |
| 4 | Mods | Atualizar um mod apagava a versão instalada **antes** de baixar a nova; queda de conexão = mod perdido. | Alta | Corrigido |
| 5 | Mods | `mod_info.json` com tipo errado ou ilegível só era tratado para `SerializationException`; outros erros derrubavam a lista. | Média | Corrigido |
| 6 | Mods | Falha ao ler a loja deixava a pasta `Summary` dentro de `MODS/`. | Baixa | Corrigido |
| 7 | Build | Não havia nenhum teste automatizado nem pacote Desktop no CI. | Média | Corrigido (testes + `.jar`) |
| 8 | Mods | Botão fica em "baixando" se o download falha. | Baixa | Roadmap |
| 9 | Bancada | Desmontar uma pilha de armas de arremesso rende fragmentos de uma só peça. | Baixa | Mantido de propósito (multiplicar abriria exploração com dardos) |

## 4. Matriz comparativa (resumo)

Referências: SPD (00-Evan) v4.0.2 estável / v4.0.3 beta; Custom PD upstream (QuasiStellar); Pixel Dungeon (watabou);
forks citados na missão. Detalhes e licenças em `REFERENCIAS.md`.

| Sistema | Custom PD (James) | Melhor referência | Adaptação necessária | Mods / Android-Desktop | Risco | Decisão |
|---|---|---|---|---|---|---|
| Base do motor/conteúdo | SPD 2.1.0 | SPD 4.0.x (2 anos de conteúdo: rework do Guerreiro, novos encantamentos, missão da cidade, trinkets, armas de arremesso em conjuntos) | Rebase completo de ~1.000 classes alteradas pelo CPD e pelo James | Quebraria mods e saves atuais | Muito alto | **Descartado nesta etapa**; ver roadmap (portar peças isoladas) |
| Segurança do download de mods | Sem validação | Prática padrão de extração segura (código próprio) | Validação canônica de caminho | Sem impacto em mods válidos | Baixo | **Implementado** |
| Atualização de mods | Apaga e baixa | Download atômico (código próprio) | Pasta temporária + troca | Compatível | Baixo | **Implementado** |
| Evolução/fragmentos | Quebrado em +II/+III | Ideia original do James | Fragmentos acumuláveis + ação TROCAR | Não afeta mods | Baixo | **Implementado** |
| Testes | Só teste visual dos andares (`teste.yml`) | SPD também não tem testes unitários | JUnit no `core` | — | Baixo | **Implementado** (base para mais testes) |
| Pacote Desktop no CI | Só APK | — | `desktop:release` | Desktop | Baixo | **Implementado** |
| QoL de forks (QoL SPD, Polished) | Já tem coleta automática, 12 atalhos, mochila 40, mira automática | Polished / QoL | Itens restantes são pequenos | — | Médio | Roadmap |
| Remixed Dungeon (scripts Lua) | Mods por JSON/assets | Remixed | Motor diferente | Incompatível | Alto | **Descartado** |
| Rebalanceamento de classes | 10+ personagens próprios | SPD 3.x/4.x | Precisa jogar e medir | — | Médio | Experimental (roadmap) |

## 5. O que foi implementado

Ver `CHANGELOG.md`. Resumo: 2 correções de jogabilidade (evolução), 4 correções no sistema de mods
(segurança e robustez), primeiro conjunto de testes automatizados e pacote Desktop gerado pelo CI.

## 6. Impacto no sistema de mods

- Mods válidos continuam funcionando sem nenhuma mudança (mesmo formato de zip e pastas).
- Zips com caminhos para fora da pasta passam a ser recusados (o mod não é instalado e o erro vai para o log).
- Atualizações não apagam mais o mod antes do download terminar. A pasta temporária `MODS_TMP` é apagada ao final.

## 7. Por que não "portar tudo do Shattered 4.0"

O jogo do James é SPD 2.1 + mudanças profundas do CPD (assets moddáveis, níveis por JSON) + ~4.500 linhas
próprias espalhadas em `Hero`, `Item`, `Weapon`, `Wand`, `Level` etc. Um rebase para 4.0 tocaria praticamente
todas essas classes, quebraria saves e mods, e não poderia ser validado jogando neste ambiente. O caminho
responsável é trazer peças isoladas, uma por vez, com teste — está detalhado no `ROADMAP.md`.
