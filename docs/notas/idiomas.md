# Idiomas

## Regra
- **O texto base é sempre em inglês** e todo texto tem **tradução em português do Brasil**. O jogo mostra o idioma
  escolhido em Ajustes. Os outros idiomas mostram inglês nos textos próprios do jogo.
- Texto novo no código: `Tr.t("English text")` (ou `Tr.n("...")` em tabelas fixas, traduzido na hora de ler) e a
  tradução em `core/src/main/assets/messages/custom/custom_pt.properties`. Mesmo inglês com dois sentidos: `Text##sentido`.
- Textos no molde do Shattered (itens, talentos, inimigos) continuam nos arquivos `messages/<área>/`: inglês no
  arquivo base e português no `_pt`, com os mesmos `%s` e `%d`.
- **Nenhuma regra do jogo pode depender do nome mostrado** (ele muda com o idioma).

## Conferir
- `python3 tools/idiomas.py` acha texto sem tradução, sobra e português solto no código; `--faltam` acrescenta o que
  falta marcado como `TRADUZIR`. Roda junto no `scripts/check.sh`.
- O teste automático joga em português; com `JAMES_IDIOMA=en` joga em inglês.

## Fica só em português
- O histórico de Mudanças (`docs/CHANGELOG.md`) e as telas das ferramentas de teste.
- Mods da loja mostram o texto que o autor do mod escreveu.
