#!/usr/bin/env bash
# Ciclo rápido: testa e (se passar) publica, conferindo o resultado a cada 15 s.
# Uso: tools/ciclo.sh [rapido|completo] [publicar]
set -u
MODE=${1:-rapido}; PUB=${2:-}
REPO=Rafajames/custom-pixel-dungeon
BR=$(git rev-parse --abbrev-ref HEAD); SHA=$(git rev-parse HEAD)
git push -q origin "$BR" 2>/dev/null || git push -qu origin "$BR"
if [ "$MODE" = rapido ]; then gh workflow run teste.yml --ref "$BR" -f rapido=1; else gh workflow run teste.yml --ref "$BR"; fi
# acha a execução deste commit
for i in $(seq 1 40); do
  RUN=$(gh api "repos/$REPO/actions/workflows/teste.yml/runs?branch=$BR&per_page=5" -q ".workflow_runs[]|select(.head_sha==\"$SHA\")|.id" | head -1)
  [ -n "$RUN" ] && break; sleep 3
done
echo "teste: run $RUN"
while :; do
  ST=$(gh api "repos/$REPO/actions/runs/$RUN" -q '.status'); [ "$ST" = completed ] && break; sleep 15
done
for i in $(seq 1 20); do
  git fetch -q --depth=1 origin relatorio
  git log -1 --format=%s FETCH_HEAD | grep -q "$SHA" && break; sleep 5
done
if ! git show FETCH_HEAD:relatorio.txt > /tmp/relatorio.txt 2>/dev/null; then
  echo "COMPILACAO FALHOU"; git show FETCH_HEAD:log.txt | grep -B2 -A4 "error:" | head -40; exit 1
fi
echo "andares OK: $(grep -c 'OK andar' /tmp/relatorio.txt)"
grep "FALHA\|FIM" /tmp/relatorio.txt
grep -q FALHA /tmp/relatorio.txt && exit 1
grep -q FIM /tmp/relatorio.txt || { echo "TESTE NAO TERMINOU"; tail -20 /tmp/relatorio.txt; exit 1; }
if [ "$PUB" = publicar ]; then
  # publicar = levar o branch para o main (só avança, nunca reescreve); o CI publica o APK do main
  git fetch -q origin main
  if git merge-base --is-ancestor origin/main HEAD; then
    git -c push.negotiate=true push -q origin "$BR":main && echo "PUBLICADO (APK pronto em ~2 min)"
  else
    echo "MAIN MUDOU POR OUTRA CONVERSA: fazer rebase em origin/main antes de publicar"; exit 1
  fi
fi
