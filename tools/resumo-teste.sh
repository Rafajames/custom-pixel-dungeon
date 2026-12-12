#!/usr/bin/env bash
# Lê o resultado do teste dos andares, escreve o resumo da execução e atualiza um comentário no PR do branch.
# Sai com erro (CI vermelho) se algo falhou ou o teste não terminou.
set -u
DIR=${1:-resultado}
REL="$DIR/relatorio.txt"
RUN_URL="${GITHUB_SERVER_URL:-https://github.com}/${GITHUB_REPOSITORY:-}/actions/runs/${GITHUB_RUN_ID:-}"
status=0

# guarda as fichas em previas/<branch>/ (branch só de imagens, sem reescrever o histórico)
publicar_previas() {
  local src=$1 pasta=$2 tmp
  tmp=$(mktemp -d)
  local url="https://x-access-token:${GH_TOKEN}@github.com/${GITHUB_REPOSITORY}.git"
  for tentativa in 1 2 3 4; do
    rm -rf "$tmp/r"
    if git clone -q --depth 1 -b previas "$url" "$tmp/r" 2>/dev/null; then :; else
      git init -q -b previas "$tmp/r" && git -C "$tmp/r" remote add origin "$url"
    fi
    mkdir -p "$tmp/r/$pasta" && rm -f "$tmp/r/$pasta"/ficha_*.png && cp "$src"/ficha_*.png "$tmp/r/$pasta/"
    git -C "$tmp/r" -c user.name=teste -c user.email=teste@users.noreply.github.com add -A
    git -C "$tmp/r" -c user.name=teste -c user.email=teste@users.noreply.github.com commit -qm "Prévia de $pasta ($GITHUB_SHA)" || return 0
    git -C "$tmp/r" push -q origin previas && return 0
    sleep $((tentativa * 3))
  done
  return 1
}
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
    eq=$(grep -o "tabela de equilíbrio: equilibrio.md ([0-9]* fora da curva)" "$REL" | grep -o "[0-9]* fora da curva")
    [ -n "$eq" ] && echo "Tabela de equilíbrio: $eq ([ver na execução]($RUN_URL))"
    if [ "$falhas" -gt 0 ]; then
      echo; echo '```'; grep "FALHA" "$REL" | head -60; echo '```'
    fi
  fi
  # prévia: fichas dos itens mudados, guardadas no branch previas para aparecerem no PR
  [ -n "${JAMES_NOVIDADES:-}" ] && [ -f "$DIR/novidades.png" ] && cp "$DIR/novidades_menu.png" "$DIR/ficha_Novidades-1-botao.png" 2>/dev/null && cp "$DIR/novidades.png" "$DIR/ficha_Novidades-2-janela.png"
  if ls "$DIR"/ficha_*.png >/dev/null 2>&1 && [ -n "${BRANCH:-}" ] && [ "$BRANCH" != main ]; then
    pasta=$(echo "$BRANCH" | tr '/' '-')
    if publicar_previas "$DIR" "$pasta"; then
      echo; echo "#### Prévia do que mudou"; echo
      for f in "$DIR"/ficha_*.png; do
        n=$(basename "$f" .png); n=${n#ficha_}
        echo "**$n**<br><img src=\"https://raw.githubusercontent.com/$GITHUB_REPOSITORY/previas/$pasta/$(basename "$f")?v=${GITHUB_RUN_ID:-0}\" width=\"480\"><br>"
      done
    fi
  fi
  echo
  echo "Commit \`${GITHUB_SHA:0:9}\` · [execução e fotos]($RUN_URL)"
} > "$DIR/resumo.md"
cat "$DIR/resumo.md" >> "${GITHUB_STEP_SUMMARY:-/dev/null}"
[ -f "$DIR/equilibrio.md" ] && { echo; cat "$DIR/equilibrio.md"; } >> "${GITHUB_STEP_SUMMARY:-/dev/null}"
cat "$DIR/resumo.md"

# comentário no PR aberto deste branch (um só, atualizado a cada envio)
if [ -n "${BRANCH:-}" ] && command -v gh >/dev/null; then
  owner=${GITHUB_REPOSITORY%%/*}
  pr=$(gh api "repos/$GITHUB_REPOSITORY/pulls?state=open&head=$owner:$BRANCH" -q '.[0].number' 2>/dev/null)
  # só o envio mais novo do branch atualiza o comentário (um teste antigo terminando depois não sobrescreve)
  [ -n "$pr" ] && [ "$(gh api "repos/$GITHUB_REPOSITORY/pulls/$pr" -q .head.sha 2>/dev/null)" != "${GITHUB_SHA:-}" ] && pr=""
  if [ -n "$pr" ]; then
    body="<!-- teste-dos-andares -->
$(cat "$DIR/resumo.md")"
    old=$(gh api "repos/$GITHUB_REPOSITORY/issues/$pr/comments?per_page=100" -q '.[] | select(.body | startswith("<!-- teste-dos-andares -->")) | .id' | head -1)
    if [ -n "$old" ]; then gh api -X PATCH "repos/$GITHUB_REPOSITORY/issues/comments/$old" -f body="$body" >/dev/null
    else gh api "repos/$GITHUB_REPOSITORY/issues/$pr/comments" -f body="$body" >/dev/null; fi
  fi
fi
exit $status
