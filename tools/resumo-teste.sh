#!/usr/bin/env bash
# Lê o resultado do teste dos andares, escreve o resumo da execução e atualiza um comentário no PR do branch.
# Sai com erro (CI vermelho) se algo falhou ou o teste não terminou.
set -u
DIR=${1:-resultado}
REL="$DIR/relatorio.txt"
RUN_URL="${GITHUB_SERVER_URL:-https://github.com}/${GITHUB_REPOSITORY:-}/actions/runs/${GITHUB_RUN_ID:-}"
status=0
{
  if [ ! -f "$REL" ]; then
    echo "### ❌ Teste dos andares: o jogo não compilou ou não abriu"
    echo '```'; grep -B2 -A4 "error:" "$DIR/log.txt" 2>/dev/null | head -40 || tail -30 "$DIR/log.txt"; echo '```'
    status=1
  else
    falhas=$(grep -c "FALHA" "$REL" || true)
    andares=$(grep -c "OK andar" "$REL" || true)
    itens=$(grep -o "OK itens conferidos=[0-9]*" "$REL" | head -1 | cut -d= -f2)
    if ! grep -q "^FIM\|FIM$" "$REL"; then
      echo "### ❌ Teste dos andares: parou no meio"; status=1
      echo '```'; tail -15 "$REL"; echo '```'
    elif [ "$falhas" -gt 0 ]; then
      echo "### ❌ Teste dos andares: $falhas falha(s)"; status=1
    else
      echo "### ✅ Teste dos andares passou"
    fi
    echo
    echo "Andares jogados: **$andares** · Itens conferidos: **${itens:-?}**"
    if [ "$falhas" -gt 0 ]; then
      echo; echo '```'; grep "FALHA" "$REL" | head -60; echo '```'
    fi
  fi
  echo
  echo "Commit \`${GITHUB_SHA:0:9}\` · [execução e fotos]($RUN_URL)"
} > "$DIR/resumo.md"
cat "$DIR/resumo.md" >> "${GITHUB_STEP_SUMMARY:-/dev/null}"
cat "$DIR/resumo.md"

# comentário no PR aberto deste branch (um só, atualizado a cada envio)
if [ -n "${BRANCH:-}" ] && command -v gh >/dev/null; then
  owner=${GITHUB_REPOSITORY%%/*}
  pr=$(gh api "repos/$GITHUB_REPOSITORY/pulls?state=open&head=$owner:$BRANCH" -q '.[0].number' 2>/dev/null)
  if [ -n "$pr" ]; then
    body="<!-- teste-dos-andares -->
$(cat "$DIR/resumo.md")"
    old=$(gh api "repos/$GITHUB_REPOSITORY/issues/$pr/comments?per_page=100" -q '.[] | select(.body | startswith("<!-- teste-dos-andares -->")) | .id' | head -1)
    if [ -n "$old" ]; then gh api -X PATCH "repos/$GITHUB_REPOSITORY/issues/comments/$old" -f body="$body" >/dev/null
    else gh api "repos/$GITHUB_REPOSITORY/issues/$pr/comments" -f body="$body" >/dev/null; fi
  fi
fi
exit $status
