# Regras técnicas (ler antes de mexer no código)

Só o que quebra o jogo se for esquecido. Onde mora cada arquivo: [indice-james.md](indice-james.md).

## Módulos
| Pasta | O que é |
|---|---|
| `SPD-classes/` | Motor (desenho, som, gravação, caminhos) |
| `core/` | O jogo. O que é do James fica em `james/` |
| `android/`, `desktop/` | Montagem do APK e da versão de PC |
| `services/` | Atualização e notícias. Não remover |
| `ios/` | Só citada no `settings.gradle`; a pasta não existe |

Versões das peças: `build.gradle` (geral) e `core/build.gradle`. Atualizar uma por vez, nunca todas juntas.

## Duas linhas de execução
A **linha dos turnos** (`Actor`) decide as ações; a **linha da tela** desenha e recebe os toques. As duas mexem na mesma partida.
- A tela só muda mochila, mapa ou criaturas quando o herói está livre. Ação que demora: `hero.busy()` **antes** de começar.
- Gravar ou ler tudo de fora do turno: `Actor.holdTurns(ms)`; se devolver `false`, **não gravar**; sempre `releaseTurns()`
  no fim. Exemplo: `GameScene.onPause`.
- Gesto do herói (`sprite.operate`) sem retorno próprio **libera o herói** quando acaba. Se o poder só cobra depois, no fim de
  um efeito, passar um retorno: `operate(pos, () -> sprite.idle())`.
- Lista que a outra linha pode mudar (mochila, criaturas): percorrer uma cópia.
- `PathFinder.distance` é uma tabela só, dividida pelas duas linhas. A busca sempre termina, mas o resultado pode ser de
  outro mapa: calcular e usar logo, sem guardar. A montagem pode falhar com as duas juntas: código da tela que anda sozinho
  só calcula caminho com `Actor.holdTurns(0)`, como a Cópia do Pacto.

## Andares e desenhos soltos
- O número do andar (`depth`) **não diz qual andar é**: dezenas dividem o mesmo número e os povoados são todos 0. Para
  lembrar um andar, guardar `Dungeon.levelName`.
- Povoado, missão, Bosque e Santuário não têm saída (`exits` vazio) nem casa sorteada (`randomRespawnCell` devolve -1).
  Código que vale para qualquer andar precisa aceitar os dois casos.
- Efeito que cria desenho próprio na tela implementa `SceneFx.Drawn`. Sem isso ele some, ou derruba o jogo, quando a
  partida é reaberta.

## O que vai gravado na partida
Não há partidas antigas para manter, mas **a partida em andamento precisa abrir depois de atualizar**.

| O que é gravado | Se mudar |
|---|---|
| Nome completo da classe de cada item, efeito e criatura | A coisa some, só com um registro em `erros.txt` |
| Nome em `HeroClass` | O personagem vira Guerreiro |
| Nome do talento em `Talent` | O talento some |
| Número do poder em `Fists` | O atalho passa a usar outro poder |

- Não mudar nome nem pasta de classe gravada. Se for inevitável, `Bundle.addAlias` na mesma mudança.
- Poder novo entra **no fim** da lista de `Fists`; nunca tirar nem reaproveitar um número. Dois branches podem escolher
  o mesmo número: conferir ao juntar o `main`.
- Campo novo: gravar em `storeInBundle`, ler em `restoreFromBundle` e aceitar que ele não exista.
- Herói e andar são dois arquivos, trocados um depois do outro.
- `GeneralAsset`: desenho novo entra **no fim**. Poções e pergaminhos exóticos acham a imagem pela posição.

## Mods
- Chamam classes do jogo pelo nome. Nunca renomear: `levels`, `levels.traps`, `plants`, `items`, `items.armor`,
  `items.weapon`, `actors.mobs`. Classe que parece sem uso nessas pastas pode ser de um mod.
- Criar inimigo sempre por `Bestiary.create(nome)`. A loja lê `store/` do `main`. Resto em [mods.md](mods.md).

## Java e Android
- **Java 17** no GitHub e em qualquer montagem do APK. Com o 21, `JsonConfigRetriever.kt` passa a usar uma função que o
  Android antigo não tem.
- Mínimo Android 4.4 (`minSdk 19`): nada de `java.util.function`, `stream()`, `List.sort`, `removeIf`, `forEach` ou
  `getOrDefault` do Java. Usar `Collections.sort` e laços comuns. Lambda pode.
- Nada confere essa regra sozinho no GitHub.

## Textos
Inglês no código e português na tradução, sempre os dois; nenhuma regra depende do nome mostrado. [idiomas.md](idiomas.md).

## Testes
- Conserto só vale se o mesmo teste **falhava antes**. Não afrouxar teste para ficar verde.
- Mudou um valor de propósito: mudar junto em `PowerTableTest.kt` ou `testes/PowerCheck.java`.
- Item novo é conferido sozinho (`testes/ItemCheck`). Poder novo entra nas duas tabelas acima.
- Como rodar: [../TESTES.md](../TESTES.md).

## Publicação
- Não mudar: pacote (`com.qsr.customspd`, instalado como `com.qsr.customspd.indev`), `pixel-james.apk`, release
  `latest`, `apk.yml` e a chave de assinatura. Qualquer um quebra a atualização do app.
- O `main` publica sozinho, só com tudo verde. [publicacao-ci.md](publicacao-ci.md).

## Não refazer (já decidido)
Não dividir `james/` em pastas nem `StaffSpecial` e `BossKinds`; não apagar poderes sem uso; não trocar a chave.
Motivos: [../IMPLEMENTACAO_AUDITORIA_2.md](../IMPLEMENTACAO_AUDITORIA_2.md), seção 13.
