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
4. **Juntar no `main`** só com o CI verde. Ao juntar, o CI publica o APK no release `latest`
   e o botão de atualizar do app já pega a versão nova.
5. **Apague o branch** depois de juntar (o GitHub oferece o botão no PR).

Regras simples:
- Um assunto por branch. Se for grande, divida em PRs menores.
- Nada vai direto para o `main` sem PR.
- Anote a mudança em `docs/CHANGELOG.md` no mesmo PR.

## Branches que não são de trabalho

| Branch | Para quê |
|---|---|
| `main` | Jogo pronto, publicado no app |
| `original` | Custom Pixel Dungeon original, sem as mudanças do James (referência para comparar) |
| `relatorio` | Resultados do teste automático dos andares (gerado pelo CI, não editar) |

Versões antigas da pilha de branches ficaram guardadas como etiquetas `arquivo/<nome>`
(Tags no GitHub). Para olhar uma: `git checkout arquivo/<nome>`.

## Onde fica cada coisa

| Pasta | Conteúdo |
|---|---|
| `core/src/main/java/com/qsr/customspd/james/` | Todo o código próprio do jogo do James |
| `core/src/test/` | Testes automáticos (rodam no CI) |
| `docs/` | Documentação (índice em `docs/README.md`) |
| `.github/workflows/apk.yml` | Testes + APK; publica o APK quando é o `main` |
| `.github/workflows/teste.yml` | Teste automático jogando os andares; resultado no branch `relatorio` |

## Publicação do APK (não quebrar)

O app procura atualização em `releases/tags/latest` e baixa `pixel-james.apk`.
O release `latest` e o nome do arquivo não podem mudar.
