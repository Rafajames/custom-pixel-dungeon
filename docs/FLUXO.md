# Como fazer uma melhoria

O jogo pronto mora no branch **`main`**. Tudo que está ali é o que o app baixa.

## Passo a passo

1. **Crie um branch a partir do `main`** com um nome que diga o que é:
   - `recurso/<nome>` — coisa nova (ex.: `recurso/arco-de-gelo`)
   - `correcao/<nome>` — conserto de bug (ex.: `correcao/escada-andar-9`)
   - `equilibrio/<nome>` — ajuste de números (ex.: `equilibrio/chefes-regiao-3`)
   - `docs/<nome>` — só documentação
   - Branches abertos pelo Claude começam com `claude/` e seguem o mesmo fluxo.
2. **Faça os commits ali.** Cada push roda os testes e gera um APK de teste
   (aba Actions → execução → artefato `apk`).
3. **Abra um PR para o `main`** (pedido de junção). O modelo do PR pede: o que muda, como testar.
4. **Juntar no `main`** só com o CI verde. Ao juntar, o CI confere tudo, publica o APK no release `latest`
   e o botão de atualizar do app já pega a versão nova.
5. **Apague o branch** depois de juntar (o GitHub oferece o botão no PR).

Regras simples:
- Um assunto por branch. Se for grande, divida em PRs menores.
- Nada é publicado sem os testes passarem: o `main` confere tudo de novo e, se algo ficar vermelho, a versão atual continua no ar.
- Anote a mudança em `docs/CHANGELOG.md` no mesmo branch.

## Atalho: testar e publicar de uma vez

`tools/ciclo.sh rapido publicar` (no branch de trabalho): roda o teste dos andares no CI e, se passar,
leva o branch para o `main` (só avança, nunca apaga nada do `main`) e espera a versão sair. Se outra pessoa/conversa publicou antes,
ele para: junte o `main` (`git merge origin/main`) e rode de novo. É o caminho usado pelo Claude quando você já aprovou a mudança.
`tools/ciclo.sh completo publicar` joga os 137 andares (para mudanças em mapas e geração de níveis).

## Branches que não são de trabalho

| Branch | Para quê |
|---|---|
| `main` | Jogo pronto, publicado no app |
| `original` | Custom Pixel Dungeon original, sem as mudanças do James (referência para comparar) |
| `relatorio` | Resultados do teste automático dos andares (gerado pelo CI, não editar) |
| `previas` | Imagens das fichas de itens que aparecem no comentário do PR (gerado pelo CI) |
| `jogador-resultados` | Resultados do robô que joga (gerado pelo `jogador.yml`) |

Versões antigas da pilha de branches ficaram guardadas como etiquetas `arquivo/<nome>`
(Tags no GitHub). Para olhar uma: `git checkout arquivo/<nome>`.

## Onde fica cada coisa

| Pasta | Conteúdo |
|---|---|
| `core/src/main/java/com/qsr/customspd/james/` | O código próprio do jogo do James. Arquivo por arquivo: [notas/indice-james.md](notas/indice-james.md) |
| `core/src/main/java/com/qsr/customspd/james/testes/` | Ferramentas de teste e cenas de prévia (não mudam a partida) |
| `core/src/test/` | Testes automáticos (rodam no CI) |
| `docs/` | Documentação (índice em `docs/README.md`) |
| `.github/workflows/apk.yml` | Checagens, testes, APK e versão de PC; no `main`, publica se tudo estiver verde |
| `.github/workflows/teste.yml` | Teste automático jogando os andares (Actions → Run workflow); resultado no branch `relatorio` |
| `.github/workflows/jogador.yml` | Robô que joga uma partida longa por personagem. Só pelo botão; resultado no branch `jogador-resultados` |
| `store/` | Mods da loja do jogo. O app lê do `main` |
| `tools/` | Scripts: `ciclo.sh` (testar/publicar) e geradores de arte e mapas (`make_*.py`) |

## Publicação do APK (não quebrar)

O app procura atualização em `releases/tags/latest` e baixa `pixel-james.apk`.
O release `latest`, o nome do arquivo, o pacote e a chave de assinatura não podem mudar.
Como a trava funciona, o que fazer quando a versão não sai e como ensaiar: `docs/notas/publicacao-ci.md`.
