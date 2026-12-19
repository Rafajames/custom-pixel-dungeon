# Publicação, CI e testes

## Como funciona
- `main` é o jogo pronto e o **único** que publica: `apk.yml` gera `pixel-james.apk` (e o zip de PC)
  no release **`latest`**. O app procura atualização ali: **não mudar o nome do release nem do arquivo.**
- Branches de trabalho `claude/...`. Publicar com `tools/ciclo.sh rapido publicar` (teste dos andares
  no CI e avança o `main`). `completo` joga os 137 andares (para mudanças em mapas).
- `teste.yml` roda teste rápido em todo push; com `vitrine=<nome>` grava prévias no branch `relatorio`.
- Anotar mudanças em `docs/CHANGELOG.md` (vira a tela de Mudanças do jogo).
- Branches antigos viraram etiquetas `arquivo/*`. `original` = jogo sem mudanças do James.
- Detalhes: `docs/FLUXO.md`, `docs/TESTES.md`.
- Checagem rápida antes de encerrar: `bash scripts/check.sh` (scripts, JSON, links das notas; sem Maven). `CHECK_FULL=1` também roda os testes Java, mas só funciona onde o Maven é liberado (o CI faz isso).
- Permissões e segredos do Claude: `.claude/settings.json` (bloqueia ler chaves e `git reset --hard`, força push e apagar branch; pedir ok para `push` no `main`). `.github/CODEOWNERS` marca os arquivos críticos.

## Limites do Claude aqui
- Não alcança Maven Central: o build só roda no CI.
- Push de branch funciona; apagar branch/etiqueta e mexer em configurações do repo não.
- Artefatos do Actions bloqueados: usar `relatorio` ou o release.
- `teste.yml` às vezes falha com "textura nao carregou": rodar de novo uma vez.
- Código: nada de APIs do Java 8 (`java.util.function`), minSdk 19.
