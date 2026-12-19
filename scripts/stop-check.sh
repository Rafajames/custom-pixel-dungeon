#!/usr/bin/env bash
# Stop hook: antes de encerrar a vez, roda scripts/check.sh.
# Se falhar, devolve o erro ao Claude para ele corrigir (uma vez só, para não entrar em laço).
input=$(cat)
if printf '%s' "$input" | grep -q '"stop_hook_active": *true'; then
  exit 0
fi
cd "$CLAUDE_PROJECT_DIR" || exit 0
out=$(bash scripts/check.sh 2>&1)
status=$?
if [ $status -ne 0 ]; then
  echo "$out" >&2
  echo "Checagem rápida falhou: corrija antes de encerrar (bash scripts/check.sh)." >&2
  exit 2
fi
exit 0
